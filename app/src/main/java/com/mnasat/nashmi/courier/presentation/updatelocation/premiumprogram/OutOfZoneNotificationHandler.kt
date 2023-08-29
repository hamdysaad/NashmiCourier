package com.mnasat.nashmi.courier.presentation.updatelocation.premiumprogram

import android.content.Context
import android.util.Log
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.push_notification.NotificationPusher
import com.mnasat.nashmi.courier.push_notification.ProgramNP
import dagger.Reusable
import dagger.hilt.android.qualifiers.ApplicationContext
import timber.log.Timber
import javax.inject.Inject

@Reusable
class OutOfZoneNotificationHandler @Inject constructor(
    @ApplicationContext private val context: Context,
    @ProgramNP private val notificationPusher: NotificationPusher
) {

    private var isPushed = false
    private val titleRes = R.string.title_warning
    private val bodyRes = R.string.out_of_zone_notification

    init {
        Timber.i("OutOfZoneNotificationHandler, init from this, isPushed: $isPushed")
    }


    fun push() {
        if (isPushed) return

        notificationPusher.push(
            context,
            context.getString(titleRes),
            context.getString(bodyRes)
        )
        isPushed = true
    }

    fun resetPushed() {
        isPushed = false
    }


}