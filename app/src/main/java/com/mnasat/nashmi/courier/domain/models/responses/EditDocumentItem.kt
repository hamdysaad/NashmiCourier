package com.mnasat.nashmi.courier.domain.models.responses

import base.shgardi.basestructure.utils.ImageHandlerSelection
import com.mnasat.nashmi.courier.presentation.utiles.EditDocumentEnum
import com.mnasat.nashmi.courier.presentation.utiles.EditDocumentStatuesEnum
import java.io.File

class EditDocumentItem(
    var id: Int? = 0,
    var title: String? = "",
    val currentImage: String? = "",
    val imageHandlerSelection: ImageHandlerSelection,
    val editDocumentType: EditDocumentEnum,
    val editDocumentStatuesType: EditDocumentStatuesEnum = EditDocumentStatuesEnum.Approved,
    var newImageSelected: File? = null,
)