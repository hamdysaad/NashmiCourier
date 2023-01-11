package base.shgardi.basestructure.app_base.auth

import com.google.gson.Gson

data class AuthData (
    var accessToken : String? = null,
    var refreshToken : String? = null,
    var fullName : String? = null,
    var email : String? = null,
    var isLoggedIn : Boolean = false
){

    override fun toString(): String {
        return Gson().toJson(this)
    }
}