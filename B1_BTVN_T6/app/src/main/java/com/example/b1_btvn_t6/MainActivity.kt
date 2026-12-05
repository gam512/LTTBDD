package com.example.b1_btvn_t6

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val auth by lazy {
        FirebaseAuth.getInstance()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {

                var currentUser by remember {
                    mutableStateOf(auth.currentUser)
                }

                var loading by remember {
                    mutableStateOf(false)
                }

                val scope = rememberCoroutineScope()

                DisposableEffect(Unit) {
                    val listener =
                        FirebaseAuth.AuthStateListener {
                            currentUser = it.currentUser
                        }

                    auth.addAuthStateListener(listener)

                    onDispose {
                        auth.removeAuthStateListener(listener)
                    }
                }

                if (currentUser != null) {

                    UthTodoUI(
                        name = currentUser?.displayName ?: "Khách",
                        email = currentUser?.email ?: "",
                        onLogout = {
                            auth.signOut()
                            currentUser = null
                        }
                    )

                } else {

                    LoginScreen(
                        loading = loading,

                        onGoogle = {
                            scope.launch {
                                loading = true

                                try {
                                    val credentialManager =
                                        CredentialManager.create(
                                            this@MainActivity
                                        )

                                    val googleOption =
                                        GetSignInWithGoogleOption
                                            .Builder(
                                                getString(
                                                    R.string.default_web_client_id
                                                )
                                            )
                                            .build()

                                    val request =
                                        GetCredentialRequest.Builder()
                                            .addCredentialOption(
                                                googleOption
                                            )
                                            .build()

                                    val result =
                                        credentialManager.getCredential(
                                            context = this@MainActivity,
                                            request = request
                                        )

                                    val googleCredential =
                                        GoogleIdTokenCredential.createFrom(
                                            result.credential.data
                                        )

                                    val firebaseCredential =
                                        GoogleAuthProvider.getCredential(
                                            googleCredential.idToken,
                                            null
                                        )

                                    auth.signInWithCredential(
                                        firebaseCredential
                                    ).addOnCompleteListener { task ->

                                        loading = false

                                        if (task.isSuccessful) {
                                            currentUser = auth.currentUser
                                        } else {
                                            Toast.makeText(
                                                this@MainActivity,
                                                task.exception?.message
                                                    ?: "Đăng nhập thất bại",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                    }

                                } catch (e: Exception) {

                                    loading = false

                                    Toast.makeText(
                                        this@MainActivity,
                                        e.message
                                            ?: "Đăng nhập thất bại",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            }
                        },

                        onGuest = {
                            loading = true

                            auth.signInAnonymously()
                                .addOnCompleteListener { task ->

                                    loading = false

                                    if (task.isSuccessful) {
                                        currentUser = auth.currentUser
                                    } else {
                                        Toast.makeText(
                                            this@MainActivity,
                                            task.exception?.message
                                                ?: "Đăng nhập thất bại",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                }
                        }
                    )
                }
            }
        }
    }
}