package com.mnasat.nashmi.courier.domain.models.responses

import com.mnasat.nashmi.courier.data.remote.configrations.AppBaseResponse

class ComplainResponse : AppBaseResponse(){
    var response : List<ComplainReasonsResponse> ?=null

}