package com.example.utils

import android.content.Context
import android.content.Intent
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await

class GoogleAuthManager(private val context: Context) {

    private val firebaseAuth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    // Web Client ID from google-services.json
    private val webClientId = "937547017065-9g7fgbs4481l902gpo7i6sk25p4sh9r8.apps.googleusercontent.com"

    private val googleSignInOptions: GoogleSignInOptions by lazy {
        GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(webClientId)
            .requestEmail()
            .build()
    }

    val googleSignInClient: GoogleSignInClient by lazy {
        GoogleSignIn.getClient(context, googleSignInOptions)
    }

    /**
     * Prepares and returns the Intent to launch the Google Sign-In Account Picker.
     * Signs out prior to returning the intent so the Account Picker is always displayed.
     */
    suspend fun getSignInIntent(): Intent {
        try {
            googleSignInClient.signOut().await()
        } catch (_: Exception) {
            // Silently handle exceptions
        }
        return googleSignInClient.signInIntent
    }

    /**
     * Processes the result Intent returned by the Google Sign-In Activity,
     * extracts the idToken, authenticates with Firebase, and returns the signed-in email.
     */
    suspend fun handleSignInResult(data: Intent?): Result<String> {
        if (data == null) {
            val msg = "لم يتم الحصول على بيانات من عملية اختيار الحساب (Data Intent is null)"
            return Result.failure(Exception(msg))
        }
        return try {
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            val account: GoogleSignInAccount = task.getResult(ApiException::class.java)
            val idToken = account.idToken ?: throw Exception("ID Token is null from Google Account")

            // Authenticate with Firebase using Google ID Token
            val authCredential = GoogleAuthProvider.getCredential(idToken, null)
            val authResult = firebaseAuth.signInWithCredential(authCredential).await()
            val user = authResult.user
            val email = user?.email ?: account.email ?: throw Exception("User email is null")

            Result.success(email)
        } catch (e: ApiException) {
            val statusDescription = when (e.statusCode) {
                10 -> "DEVELOPER_ERROR (رمز 10): عدم تطابق SHA-1 أو اسم الحزمة في Google Cloud / Firebase"
                12500 -> "SIGN_IN_FAILED (رمز 12500): فشل تسجيل الدخول من خلال خدمات Google Play"
                12501 -> "SIGN_IN_CANCELLED (رمز 12501): تم إلغاء اختيار الحساب"
                7 -> "NETWORK_ERROR (رمز 7): خطأ في الاتصال بالشبكة"
                else -> "رمز الخطأ ${e.statusCode}: ${e.localizedMessage ?: e.message}"
            }
            Result.failure(Exception(statusDescription))
        } catch (e: Exception) {
            val systemMsg = e.localizedMessage ?: e.message ?: "حدث خطأ غير متوقع أثناء تسجيل الدخول"
            Result.failure(Exception(systemMsg))
        }
    }

    fun signOut() {
        try {
            firebaseAuth.signOut()
            googleSignInClient.signOut()
        } catch (_: Exception) {
            // Silently handle exception
        }
    }

    fun getCurrentUserEmail(): String? {
        return try {
            firebaseAuth.currentUser?.email
        } catch (_: Exception) {
            null
        }
    }
}
