package base.shgardi.basestructure.base.authentication.verificationActivity.model.set_user_password

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

class Response : Serializable {

    var accessToken: String? = null
    @SerializedName("refreshToken")
    @Expose
    var refreshToken: String? = null
    @SerializedName("isComplete")
    @Expose
    var isComplete: Boolean? = null
    @SerializedName("isActivated")
    @Expose
    var isActivated: Boolean? = null
    @SerializedName("isSuspended")
    @Expose
    var isSuspended: Boolean? = null
    @SerializedName("hasPassword")
    @Expose
    var hasPassword: Boolean? = null

    companion object {
        private const val serialVersionUID = 9028472233792934711L
    }

}
