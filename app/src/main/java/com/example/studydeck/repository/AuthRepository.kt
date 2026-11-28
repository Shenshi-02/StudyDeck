package com.example.studydeck.repository

import com.example.studydeck.models.User
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException

class AuthRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    fun currentUser(): User? {
        val user = auth.currentUser ?: return null
        val email = user.email ?: ""
        return User(user.uid, email.substringBefore("@"), email)
    }

    fun isLoggedIn(): Boolean = auth.currentUser != null

    fun register(
        name: String,
        email: String,
        password: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(email.trim(), password)
            .addOnCompleteListener { task ->
                val user = auth.currentUser
                if (!task.isSuccessful || user == null) {
                    onResult(false, authMessage(task.exception, true))
                    return@addOnCompleteListener
                }

                val profile = hashMapOf(
                    "displayName" to name.trim(),
                    "email" to email.trim(),
                    "createdAt" to FieldValue.serverTimestamp()
                )

                db.collection("users").document(user.uid)
                    .set(profile)
                    .addOnSuccessListener { onResult(true, null) }
                    .addOnFailureListener { error ->
                        user.delete()
                        onResult(false, dbMessage(error))
                    }
            }
    }

    fun login(email: String, password: String, onResult: (Boolean, String?) -> Unit) {
        auth.signInWithEmailAndPassword(email.trim(), password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onResult(true, null)
                } else {
                    onResult(false, authMessage(task.exception, false))
                }
            }
    }

    fun logout() {
        auth.signOut()
    }

    fun loadDisplayName(onResult: (String?) -> Unit) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            onResult(null)
            return
        }
        db.collection("users").document(uid).get()
            .addOnSuccessListener { document -> onResult(document.getString("displayName")) }
            .addOnFailureListener { onResult(null) }
    }

    private fun authMessage(error: Exception?, isRegister: Boolean): String = when (error) {
        is FirebaseAuthUserCollisionException -> "An account with this email already exists"
        is FirebaseAuthWeakPasswordException -> "Password must be at least 6 characters"
        is FirebaseAuthInvalidCredentialsException ->
            if (isRegister) "Enter a valid email address" else "Incorrect email or password"
        is FirebaseAuthInvalidUserException -> "Incorrect email or password"
        is FirebaseNetworkException -> "No internet connection"
        else -> error?.localizedMessage ?: "Something went wrong"
    }

    private fun dbMessage(error: Exception): String {
        val denied = error is FirebaseFirestoreException &&
                error.code == FirebaseFirestoreException.Code.PERMISSION_DENIED
        return if (denied) {
            "Permission denied. Check your Firestore rules."
        } else {
            error.localizedMessage ?: "Something went wrong"
        }
    }
}