package com.mnasat.nashmi.courier.presentation.utiles

import base.shgardi.basestructure.App_base.INTERCOM_USER_TYPE
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.ProfileResponse
import io.intercom.android.sdk.Intercom
import io.intercom.android.sdk.UserAttributes
import io.intercom.android.sdk.identity.Registration

fun registerIntercomUser(userId: String) {
    val registration = Registration.create().withUserId(userId)
    Intercom.client().registerIdentifiedUser(registration)
}

fun logoutFromIntercom() {
    Intercom.client().logout()
}

fun initIntercomUserData(profilePrefs: ProfileResponse.ProfileInfo) {
    val userAttributes = UserAttributes.Builder()
            .apply {
                withUserId(profilePrefs.nationalId)
                withName(profilePrefs.fullName)
                withEmail(profilePrefs.email)
                withPhone(profilePrefs.phoneNumber)
                withCustomAttribute(INTERCOM_USER_TYPE, USER_TYPE)
            }.build()
    Intercom.client().updateUser(userAttributes)
    Intercom.client().handlePushMessage()
}
