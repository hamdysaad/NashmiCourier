package base.shgardi.basestructure.app_base.data

import base.shgardi.basestructure.data_layer.BaseResponseModel
import com.google.gson.annotations.Expose


open class AppBaseResponse : BaseResponseModel() {
    @Expose
    var status: String? = null
    var errorMessage: String? = null
    @Expose
    var message: String? = null

    override fun getError(): String? {
        return if (status?.equals("Failure") == true) (errorMessage ?: message) else null
    }

    override fun getSuccess(): Any? {
        return status?.equals("Success")
    }

    override fun isEmpty(): Boolean? {
        return false
    }


    override fun isError(): Boolean {
        return status?.equals("Failure") == true
    }


    override fun getMessageError(): String? {
        return errorMessage ?: message
    }

}