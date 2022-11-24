package com.mnasat.nashmi.courier.domain.models.responses

import java.io.Serializable
import com.google.gson.annotations.Expose

class GetCheckPhoneNumberWithPasswordResponse : AppBaseResponse() ,Serializable {

    @Expose
    var checkPhoneNumberWithPasswordResponse: CheckPhoneNumberWithPasswordResponse? = null

}
