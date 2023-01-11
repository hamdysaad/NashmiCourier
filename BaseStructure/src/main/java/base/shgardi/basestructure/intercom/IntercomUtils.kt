package base.shgardi.basestructure.intercom

import android.app.Application
import base.shgardi.basestructure.app_base.INTERCOM_ORDER_ID
import base.shgardi.basestructure.app_base.INTERCOM_USER_TYPE
import base.shgardi.basestructure.huawei.push_notification.ShgardiRemoteMessages
import io.intercom.android.sdk.Intercom
import io.intercom.android.sdk.UserAttributes
import io.intercom.android.sdk.identity.Registration
import io.intercom.android.sdk.push.IntercomPushClient
import java.util.*


val intercomPushClient = IntercomPushClient()

fun registerIntercomUser(email: String) {
    val registration = Registration.create().withUserId(email)
    Intercom.client().registerIdentifiedUser(registration)
}

fun startIntercom() {
    Intercom.client().displayMessenger()
}

fun logoutFromIntercom() {
    Intercom.client().logout()
}

fun initIntercomUserData(
    userId: String,
    name: String?,
    email: String?,
    phoneNumber: String?,
    orderId: String?,
    userType: String?
) {
    val userAttributes = UserAttributes.Builder()
        .apply {
            withLanguageOverride(Locale.getDefault().language)
            withName(name)
            withEmail(email)
            withUserId(userId)
            withPhone(phoneNumber)
            withCustomAttribute(INTERCOM_USER_TYPE, userType)
            withCustomAttribute(INTERCOM_ORDER_ID, orderId)
        }.build()
    Intercom.client().updateUser(userAttributes)
    Intercom.client().handlePushMessage()
}

fun initIntercom(apiKey: String?, appId: String?, application: Application) {
    Intercom.initialize(application, apiKey, appId);
}

fun sendTokenToServer(application: Application, token: String?) {
    intercomPushClient.sendTokenToIntercom(
        application, token.orEmpty()
    )
}

fun handlePush(application: Application, remoteMessage: ShgardiRemoteMessages) {
    if (intercomPushClient.isIntercomPush(remoteMessage.data))
        intercomPushClient.handlePush(application, remoteMessage.data)
}