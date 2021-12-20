package com.mnasat.nashmi.courier.domain.models.responses

import base.shgardi.basestructure.data_layer.BaseResponseModel
import com.bumptech.glide.load.ImageHeaderParser
import com.mnasat.nashmi.courier.data.remote.configrations.AppBaseResponse

class UpdateDocumentResponse  : AppBaseResponse(){

    val isComplete: Boolean = false
//    val images : ArrayList<documentImage>
}

//data class documentImage(
//    imageType: Int
//)