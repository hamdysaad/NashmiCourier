package com.mnasat.nashmi.courier.domain.models.responses

import java.io.Serializable
import com.google.gson.annotations.Expose
import com.mnasat.nashmi.courier.data.remote.configrations.AppBaseResponse

class GetCheckPhoneNumberWithPasswordResponse : AppBaseResponse() ,Serializable {

    @Expose
    var checkPhoneNumberWithPasswordResponse: CheckPhoneNumberWithPasswordResponse? = null

    companion object {
        private const val serialVersionUID = 2100911391393211168L
    }

}
