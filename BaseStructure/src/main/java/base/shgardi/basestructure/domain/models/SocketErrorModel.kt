package base.shgardi.basestructure.domain.models
import com.google.gson.Gson
import com.google.gson.JsonObject

enum class SocketErrorEnum(val value: Int) {
    UNAUTHORIZED(0),
    OBJECT_NOT_REFERENCE(2),
    UNKNOWN(-1),
}

fun Int?.toSocketErrorEnum() = when (this) {
    SocketErrorEnum.UNAUTHORIZED.value -> SocketErrorEnum.UNAUTHORIZED
    else -> SocketErrorEnum.UNKNOWN
}

class SocketErrorModel(
    private val errorType: Int? = null,
    private var message: String? = null
) {

    fun isUnAuthorized() = errorType == SocketErrorEnum.UNAUTHORIZED.value
    fun getErrorType() = errorType.toSocketErrorEnum()
    fun getMessage() = message ?: ""

    companion object {
        fun toSocketErrorHandler(json: String?) = try {
            Gson().fromJson(json, SocketErrorModel::class.java)
        } catch (ex: java.lang.Exception) {
            ex.printStackTrace()
            null
        }
    }
}
