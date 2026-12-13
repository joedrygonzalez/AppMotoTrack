package iticbcn.appmototrack

import iticbcn.appmototrack.models.User

object UsuarioRepository {
    private val Users = mutableMapOf<String, User>()
    var currentUserEmail: String? = null

    fun exist(email: String): Boolean =
        Users.containsKey(email.trim().lowercase())

    fun sign(user: User) {
        Users[user.email.trim().lowercase()] = user
        currentUserEmail = user.email
    }

    // Devuelve el usuario si las credenciales son correctas, o null si no
    fun autenticar(email: String, password: String): User? {
        val user = Users[email.trim().lowercase()] ?: return null
        return if (user.password == password) {
            currentUserEmail = user.email
            user
        } else {
            null
        }
    }

    fun getUser(email: String): User? {
        return Users[email.trim().lowercase()]
    }
}
