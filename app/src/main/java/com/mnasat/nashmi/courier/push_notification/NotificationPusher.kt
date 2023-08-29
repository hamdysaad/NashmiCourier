package com.mnasat.nashmi.courier.push_notification

import android.content.Context

interface NotificationPusher {
    fun push(context: Context, title: String, body: String)
    fun playSound(context: Context)
}