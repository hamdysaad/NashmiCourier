package com.mnasat.nashmi.courier.utilis

import io.intercom.android.sdk.Intercom
import io.intercom.android.sdk.identity.Registration

fun registerIntercomUser(userId : String){
    val registration = Registration.create().withUserId(userId)
    Intercom.client().registerIdentifiedUser(registration)
}

fun logoutFromIntercom() {
    Intercom.client().logout()
}