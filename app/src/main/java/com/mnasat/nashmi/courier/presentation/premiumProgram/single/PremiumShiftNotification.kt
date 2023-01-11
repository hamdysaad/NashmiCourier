package com.mnasat.nashmi.courier.presentation.premiumProgram.single

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.clean.domain.useCases.base.NashmiApplication
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto.RunningShift
import com.mnasat.nashmi.courier.presentation.premiumProgram.to12Hour


open class PremiumShiftNotification {
    private var nextShift: RunningShift? = null

    fun withShift(shift: RunningShift): PremiumShiftNotification {
        nextShift = shift
        return this
    }

    fun push() {
        nextShift ?: return

        val builder = NotificationCompat.Builder(getContext(), Companion.CHANNEL_ID)
            .setSmallIcon(R.drawable.garantee_program)
            .setContentTitle(getTitle())
            .setContentText(getBody())
            .setAutoCancel(true)
            .setStyle(NotificationCompat.BigTextStyle().bigText(getBody()))
            .setSmallIcon(R.mipmap.ic_launcher)
            .setVibrate(longArrayOf(1000, 1000, 1000, 1000, 1000))
            .setPriority(NotificationCompat.PRIORITY_HIGH)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = getContext().getString(R.string.premium_program)
            val descriptionText = getContext().getString(R.string.premium_program)
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel(Companion.CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager =
                getContext().getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }


        with(NotificationManagerCompat.from(getContext())) {
            notify(Companion.notificationId, builder.build())
        }

        playSound()
    }

    private fun playSound() {
        val notification = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val r = RingtoneManager.getRingtone(getContext(), notification)
        r.play()
    }

    private fun getTitle() = getContext().getString(R.string.premium_program)

    protected fun getContext() = NashmiApplication.context

    open fun getBody() =
        getContext().getString(R.string.there_is_an_upcoming_shift)
            .plus(" ")
            .plus(nextShift?.timeFrom?.to12Hour()).plus(" ")
            .plus(getContext().getString(R.string.till)).plus(" ")
            .plus(nextShift?.timeTo?.to12Hour())

    companion object {
        private const val CHANNEL_ID = "premiumShiftStart"
        private const val notificationId = 377353232
    }
}