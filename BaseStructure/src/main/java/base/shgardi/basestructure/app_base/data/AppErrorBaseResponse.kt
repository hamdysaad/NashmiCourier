package base.shgardi.basestructure.app_base.data


class AppErrorBaseResponse : AppBaseResponse() {

    override fun getSuccess(): Any? {return false}
}


data class DataError(
    val message : String ? = null,
    val Reason : String ? = null
)