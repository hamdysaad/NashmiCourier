package com.mnasat.nashmi.courier.presentation.courierprofile

interface OnDocumentListener {

   fun onShowSaveButton (show: Boolean, checkOtherItems: Boolean=false)
   fun onEnableSaveButton(enable : Boolean)
}