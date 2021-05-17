package com.mnasat.nashmi.courier.fcm

import com.google.firebase.messaging.FirebaseMessaging

object MyFirebaseMessagingInstance {


    var myInstance: FirebaseMessaging? = null

    fun getInstance(): FirebaseMessaging? {
        if (myInstance == null)
            myInstance = FirebaseMessaging.getInstance()

        return myInstance
    }

}