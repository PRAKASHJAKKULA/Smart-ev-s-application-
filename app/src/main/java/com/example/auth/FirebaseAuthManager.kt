package com.example.auth

import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed class AuthUiState {
    object Idle : AuthUiState()
    object Loading : AuthUiState()
    data class Authenticated(val user: FirebaseUser, val displayName: String, val email: String) : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}

class FirebaseAuthManager {

    private val auth: FirebaseAuth? by lazy {
        try {
            FirebaseAuth.getInstance()
        } catch (e: Throwable) {
            Log.w("FirebaseAuthManager", "Firebase Auth initialization notice: ${e.message}")
            null
        }
    }

    private val _authState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val authState: StateFlow<AuthUiState> = _authState.asStateFlow()

    private var authListener: FirebaseAuth.AuthStateListener? = null

    init {
        initAuthStateListener()
    }

    private fun initAuthStateListener() {
        auth?.let { firebaseAuth ->
            authListener = FirebaseAuth.AuthStateListener { fa ->
                val currentUser = fa.currentUser
                if (currentUser != null) {
                    _authState.value = AuthUiState.Authenticated(
                        user = currentUser,
                        displayName = currentUser.displayName ?: currentUser.email?.substringBefore("@") ?: "EV Rider",
                        email = currentUser.email ?: ""
                    )
                } else {
                    _authState.value = AuthUiState.Idle
                }
            }
            authListener?.let { firebaseAuth.addAuthStateListener(it) }
        } ?: run {
            _authState.value = AuthUiState.Idle
        }
    }

    fun getCurrentUser(): FirebaseUser? = auth?.currentUser

    fun signUpWithEmail(
        email: String,
        pass: String,
        displayName: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        val firebaseAuth = auth
        if (firebaseAuth == null) {
            onResult(false, "Firebase service is unavailable or not configured.")
            return
        }

        if (email.isBlank() || pass.isBlank()) {
            onResult(false, "Email and password cannot be empty.")
            return
        }

        if (pass.length < 6) {
            onResult(false, "Password must be at least 6 characters.")
            return
        }

        _authState.value = AuthUiState.Loading

        firebaseAuth.createUserWithEmailAndPassword(email.trim(), pass)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = firebaseAuth.currentUser
                    if (user != null && displayName.isNotBlank()) {
                        val profileUpdates = UserProfileChangeRequest.Builder()
                            .setDisplayName(displayName)
                            .build()

                        user.updateProfile(profileUpdates).addOnCompleteListener {
                            _authState.value = AuthUiState.Authenticated(
                                user = user,
                                displayName = displayName,
                                email = user.email ?: email
                            )
                            onResult(true, null)
                        }
                    } else if (user != null) {
                        _authState.value = AuthUiState.Authenticated(
                            user = user,
                            displayName = user.email?.substringBefore("@") ?: "EV Rider",
                            email = user.email ?: email
                        )
                        onResult(true, null)
                    } else {
                        onResult(true, null)
                    }
                } else {
                    val errMsg = task.exception?.localizedMessage ?: "Failed to create account"
                    _authState.value = AuthUiState.Error(errMsg)
                    onResult(false, errMsg)
                }
            }
    }

    fun signInWithEmail(
        email: String,
        pass: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        val firebaseAuth = auth
        if (firebaseAuth == null) {
            onResult(false, "Firebase service is unavailable or not configured.")
            return
        }

        if (email.isBlank() || pass.isBlank()) {
            onResult(false, "Email and password cannot be empty.")
            return
        }

        _authState.value = AuthUiState.Loading

        firebaseAuth.signInWithEmailAndPassword(email.trim(), pass)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = firebaseAuth.currentUser
                    if (user != null) {
                        _authState.value = AuthUiState.Authenticated(
                            user = user,
                            displayName = user.displayName ?: user.email?.substringBefore("@") ?: "EV Rider",
                            email = user.email ?: email
                        )
                    }
                    onResult(true, null)
                } else {
                    val errMsg = task.exception?.localizedMessage ?: "Invalid email or password"
                    _authState.value = AuthUiState.Error(errMsg)
                    onResult(false, errMsg)
                }
            }
    }

    fun sendPasswordResetEmail(
        email: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        val firebaseAuth = auth
        if (firebaseAuth == null) {
            onResult(false, "Firebase service is unavailable or not configured.")
            return
        }

        if (email.isBlank()) {
            onResult(false, "Please enter your email address to reset password.")
            return
        }

        firebaseAuth.sendPasswordResetEmail(email.trim())
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onResult(true, null)
                } else {
                    val errMsg = task.exception?.localizedMessage ?: "Failed to send reset email."
                    onResult(false, errMsg)
                }
            }
    }

    fun signOut() {
        auth?.signOut()
        _authState.value = AuthUiState.Idle
    }

    fun clearError() {
        if (_authState.value is AuthUiState.Error) {
            _authState.value = AuthUiState.Idle
        }
    }
}
