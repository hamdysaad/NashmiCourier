package com.mnasat.nashmi.courier.ui.activity.verification

import android.app.Activity
import android.content.Intent
import com.mnasat.nashmi.courier.utilis.USER_PHONE_NUMBER

fun startActivity(context: Activity, cls: Class<*>, userPhoneNumber: String) {
    val intent = Intent(context, cls)
    intent.putExtra(USER_PHONE_NUMBER,userPhoneNumber)
    context.finish()
    context.startActivity(intent)
}