package com.mnasat.nashmi.courier.domain.models.responses

import com.google.gson.annotations.Expose
import com.shgardi.network.AppBaseResponse
import java.io.Serializable

class GetCheckPhoneNumberWithPasswordResponse : AppBaseResponse(), Serializable {

    @Expose
    var checkPhoneNumberWithPasswordResponse: CheckPhoneNumberWithPasswordResponse? = null

}
