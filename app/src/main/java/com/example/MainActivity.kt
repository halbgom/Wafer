package com.example

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.fragment.app.FragmentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.example.ui.screens.WaferMainApp
import com.example.ui.theme.WaferTheme
import com.example.ui.viewmodel.MainViewModel
import com.example.utils.GoogleAuthManager
import kotlinx.coroutines.launch

class MainActivity : FragmentActivity() {

    private val mainViewModel: MainViewModel by viewModels()
    private lateinit var googleAuthManager: GoogleAuthManager

    private var onSignInResult: ((Result<String>) -> Unit)? = null

    private val googleSignInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        lifecycleScope.launch {
            if (result.data != null) {
                val res = googleAuthManager.handleSignInResult(result.data)
                onSignInResult?.invoke(res)
            } else {
                val cancelMsg = "لم يتم اختيار حساب Google (resultCode=${result.resultCode})"
                onSignInResult?.invoke(
                    Result.failure(Exception(cancelMsg))
                )
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            enableEdgeToEdge()
        } catch (_: Exception) {
            // Edge to edge fallback
        }

        try {
            googleAuthManager = GoogleAuthManager(this)
        } catch (_: Exception) {
            // Handle offline/no-auth manager initialization gracefully
        }

        // Initialize Google Mobile Ads SDK on a background thread
        lifecycleScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            try {
                com.google.android.gms.ads.MobileAds.initialize(this@MainActivity) {}
            } catch (_: Exception) {
                // Silently handle if offline or missing play services
            }
        }

        try {
            setContent {
                val settingsState by mainViewModel.settingsState.collectAsState()
                val isDarkSystem = isSystemInDarkTheme()
                val themeMode = settingsState?.themeMode ?: if (settingsState?.isSystemTheme == false) (if (settingsState?.isDarkMode == true) "DARK" else "LIGHT") else "SYSTEM"
                val useDarkMode = when (themeMode) {
                    "DARK" -> true
                    "LIGHT" -> false
                    else -> isDarkSystem
                }
                val themeAccentHex = settingsState?.accentColorHex ?: "#10B981"

                val firebaseUserEmail = try {
                    if (::googleAuthManager.isInitialized) googleAuthManager.getCurrentUserEmail() else null
                } catch (_: Exception) {
                    null
                }
                val savedEmail = settingsState?.userEmail?.takeIf { it.isNotBlank() }
                var loggedInUserEmail by remember(firebaseUserEmail, savedEmail) {
                    mutableStateOf(firebaseUserEmail ?: savedEmail)
                }

                LaunchedEffect(Unit) {
                    if (loggedInUserEmail != null) {
                        mainViewModel.autoSyncOnLaunch()
                    }
                }

                WaferTheme(
                    darkTheme = useDarkMode,
                    accentColorHex = themeAccentHex
                ) {
                    WaferMainApp(
                        viewModel = mainViewModel,
                        userEmail = loggedInUserEmail,
                        onGoogleSignInClick = {
                            if (!::googleAuthManager.isInitialized) {
                                Toast.makeText(this@MainActivity, "خدمة جوجل غير متوفرة", Toast.LENGTH_SHORT).show()
                                return@WaferMainApp
                            }
                            if (loggedInUserEmail != null) {
                                try {
                                    googleAuthManager.signOut()
                                } catch (_: Exception) {}
                                mainViewModel.updateUserEmail(null)
                                loggedInUserEmail = null
                                Toast.makeText(this, "تم تسجيل الخروج بنجاح", Toast.LENGTH_SHORT).show()
                            } else {
                                onSignInResult = { result ->
                                    result.onSuccess { email ->
                                        loggedInUserEmail = email
                                        mainViewModel.updateUserEmail(email)
                                        val uid = try {
                                            com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid
                                        } catch (_: Exception) { null }
                                        mainViewModel.syncOnNewSignIn(uid)
                                        Toast.makeText(
                                            this@MainActivity,
                                            "تم تسجيل الدخول بنجاح: $email",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }.onFailure { error ->
                                        val errorMsg = error.localizedMessage ?: "فشل تسجيل الدخول بـ Google"
                                        Toast.makeText(
                                            this@MainActivity,
                                            errorMsg,
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                }

                                lifecycleScope.launch {
                                    try {
                                        val signInIntent = googleAuthManager.getSignInIntent()
                                        googleSignInLauncher.launch(signInIntent)
                                    } catch (e: Exception) {
                                        Toast.makeText(
                                            this@MainActivity,
                                            e.localizedMessage ?: "حدث خطأ أثناء فتح قائمة الحسابات",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                }
                            }
                        }
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
