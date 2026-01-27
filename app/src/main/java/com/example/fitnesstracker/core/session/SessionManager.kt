package com.example.fitnesstracker.core.session

import com.example.fitnesstracker.domain.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages the current user session in memory.
 * For production, consider using DataStore for persistence.
 */
@Singleton
class SessionManager @Inject constructor() {

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    val isLoggedIn: Boolean
        get() = _currentUser.value != null

    val userId: Int?
        get() = _currentUser.value?.id

    fun setUser(user: User) {
        _currentUser.value = user
    }

    fun clearSession() {
        _currentUser.value = null
    }
}
