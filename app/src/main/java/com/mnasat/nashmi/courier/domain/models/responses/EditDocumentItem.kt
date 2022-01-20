package com.mnasat.nashmi.courier.domain.models.responses

import base.shgardi.basestructure.utils.ImageHandlerSelection
import java.io.File

class EditDocumentItem(
    var id: Int? = 0,
    var title: String? = "",
    var currentImage: String? = "",
    var updatedImage: String? = "",
    val imageHandlerSelection: ImageHandlerSelection,
    val editDocumentType: Int,
    var editDocumentStatuesType: Int?=0,
    var newImageSelected: File? = null,
)