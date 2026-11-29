package iticbcn.appmototrack

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import iticbcn.appmototrack.models.User

sealed class EstadoLogin {
    data class Exitoso(val usuario: User) : EstadoLogin()
    data class Error(val mensaje: String) : EstadoLogin()
}

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val _estado = MutableLiveData<EstadoLogin>()
    val estado: LiveData<EstadoLogin> = _estado

    fun iniciarSesion(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            val mensajeError = getApplication<Application>().getString(R.string.ErrIncompleteFields)
            _estado.value = EstadoLogin.Error(mensajeError)
            return
        }

        val usuario = UsuarioRepository.autenticar(email, password)
        _estado.value = if (usuario != null) {
            EstadoLogin.Exitoso(usuario)
        } else {
            val mensajeError = getApplication<Application>().getString(R.string.ErrPassEmailIncorrect)
            EstadoLogin.Error(mensajeError)
        }
    }
}
