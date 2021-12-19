package com.mnasat.nashmi.courier.presentation.courierprofile

import androidx.appcompat.widget.AppCompatImageView
import com.mnasat.nashmi.courier.domain.models.responses.EditDocumentItem

interface OnDocumentListener {

   fun onShowSaveButton (show : Boolean)
   fun onEnableSaveButton(enable : Boolean)
}