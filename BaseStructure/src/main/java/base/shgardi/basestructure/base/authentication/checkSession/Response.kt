package base.shgardi.basestructure.base.authentication.checkSession

data class Response(
    val accessTokenIsValid: Boolean,
    val refreshTokenIsValid: Boolean
) {
    fun isValid(): Boolean? {
        return refreshTokenIsValid
    }
}