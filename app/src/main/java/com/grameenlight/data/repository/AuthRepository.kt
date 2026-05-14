package com.grameenlight.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.grameenlight.data.remote.FirebaseService
import com.grameenlight.domain.UserRole
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val firebaseService: FirebaseService,
    private val auth: FirebaseAuth
) {
    val isLoggedIn: Boolean get() = auth.currentUser != null

    suspend fun login(email: String, password: String) = firebaseService.login(email, password)

    suspend fun signup(email: String, password: String, role: UserRole) =
        firebaseService.signup(email, password, role)

    fun logout() = auth.signOut()
}
