package uk.ac.tees.mad.s3603252.habittracker.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class AuthState(
    val loading: Boolean = false,
    val error: String? = null
)

class AuthViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> = _state.asStateFlow()

    val isLoggedIn: Boolean get() = auth.currentUser != null
    val email: String? get() = auth.currentUser?.email

    fun login(email: String, password: String, onSuccess: () -> Unit) =
        run(onSuccess) { auth.signInWithEmailAndPassword(email.trim(), password).await() }

    fun register(email: String, password: String, onSuccess: () -> Unit) =
        run(onSuccess) { auth.createUserWithEmailAndPassword(email.trim(), password).await() }

    fun logout() = auth.signOut()

    fun clearError() { _state.value = _state.value.copy(error = null) }

    private fun run(onSuccess: () -> Unit, block: suspend () -> Unit) {
        viewModelScope.launch {
            _state.value = AuthState(loading = true)
            try {
                block()
                _state.value = AuthState()
                onSuccess()
            } catch (e: Exception) {
                _state.value = AuthState(error = e.localizedMessage ?: "Something went wrong")
            }
        }
    }
}