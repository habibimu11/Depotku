package id.co.depotku.ui
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.co.depotku.data.AppUser
import id.co.depotku.data.DepotRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed interface LoginState {
    data object SignedOut : LoginState
    data object Submitting : LoginState
    data class SignedIn(val user: AppUser) : LoginState
    data class Error(val message: String) : LoginState
}
class LoginViewModel : ViewModel() {
    private val repo = DepotRepository()
    private val _state = MutableStateFlow<LoginState>(LoginState.SignedOut)
    val state: StateFlow<LoginState> = _state
    fun login(email: String, password: String) {
        viewModelScope.launch {
            _state.value = LoginState.Submitting
            val result = repo.signIn(email, password)
            _state.value = result.fold({ LoginState.SignedIn(it) }, { LoginState.Error(it.message ?: "Login gagal") })
        }
    }
    fun logout() { repo.signOut(); _state.value = LoginState.SignedOut }
}
