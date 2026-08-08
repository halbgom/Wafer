package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import com.example.ui.screens.WaferMainApp
import com.example.ui.theme.WaferTheme
import com.example.ui.viewmodel.MainViewModel
import com.example.utils.GoogleAuthManager
import kotlinx.coroutines.launch

class MainActivity : FragmentActivity() {
    private val mainViewModel: MainViewModel by viewModels()
    private var googleAuthManager: GoogleAuthManager? = null
    private var onSignInResult: ((Result<String>) -> Unit)? = null

    private val googleSignInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        lifecycleScope.launch {
            try {
                if (result.data != null && googleAuthManager != null) {
                    val res = googleAuthManager!!.handleSignInResult(result.data)
                    onSignInResult?.invoke(res)
                } else {
                    val cancelMsg = "إلغاء تسجيل الدخول"
                    onSignInResult?.invoke(Result.failure(Exception(cancelMsg)))
                }
            } catch (e: Exception) {
                onSignInResult?.invoke(Result.failure(e))
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        try {
            googleAuthManager = GoogleAuthManager(this)
        } catch (_: Exception) {
            // تجاهل الخطأ في حال عدم دعم الخدمات
        }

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
            
            val firebaseUserEmail = try { googleAuthManager?.getCurrentUserEmail() } catch (_: Exception) { null }
            val savedEmail = settingsState?.userEmail?.takeIf { it.isNotBlank() }
            var loggedInUserEmail by remember(firebaseUserEmail, savedEmail) {
                mutableStateOf(firebaseUserEmail ?: savedEmail ?: "guest@wafer.local")
            }

            WaferTheme(
                darkTheme = useDarkMode,
                accentColorHex = themeAccentHex
            ) {
                WaferMainApp(
                    viewModel = mainViewModel,
                    userEmail = loggedInUserEmail,
                    onGoogleSignInClick = {
                        if (googleAuthManager != null) {
                            onSignInResult = { result ->
                                result.onSuccess { email ->
                                    loggedInUserEmail = email
                                    mainViewModel.updateUserEmail(email)
                                    mainViewModel.syncDataToFirestore()
                                }.onFailure { error ->
                                    Toast.makeText(this@MainActivity, error.localizedMessage ?: "خطأ في تسجيل الدخول", Toast.LENGTH_SHORT).show()
                                }
                            }
                            lifecycleScope.launch {
                                try {
                                    val signInIntent = googleAuthManager!!.getSignInIntent()
                                    googleSignInLauncher.launch(signInIntent)
                                } catch (e: Exception) {
                                    Toast.makeText(this@MainActivity, "يتعذر تشغيل تسجيل الدخول حالياً", Toast.LENGTH_SHORT).show()
                                }
                            }
                        } else {
                            Toast.makeText(this, "وضع الزائر مفعل", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }
        }
    }
}
