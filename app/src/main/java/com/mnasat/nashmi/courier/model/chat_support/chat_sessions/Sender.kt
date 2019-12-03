package com.mnasat.nashmi.model.chat_support.chat_sessions

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

class Sender : Serializable {

    @SerializedName("id")
    @Expose
    var id: String? = null
    @SerializedName("name")
    @Expose
    var name: String? = null
    @SerializedName("lastName")
    @Expose
    var lastName: String? = null
    @SerializedName("phoneNumber")
    @Expose
    var phoneNumber: String? = null
    @SerializedName("profileImageURL")
    @Expose
    var profileImageURL: String? = null
    @SerializedName("language")
    @Expose
    var language: String? = null
    @SerializedName("userType")
    @Expose
    var userType: Int? = null
    @SerializedName("userTypeName")
    @Expose
    var userTypeName: String? = null
    @SerializedName("email")
    @Expose
    var email: String? = null
    @SerializedName("gender")
    @Expose
    var gender: String? = null
    @SerializedName("deviceTypeName")
    @Expose
    var deviceTypeName: String? = null

    companion object {
        private const val serialVersionUID = 820401423729240003L
    }

}
