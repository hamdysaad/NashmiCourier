package com.mnasat.nashmi.courier.presentation.assigning

import android.media.MediaActionSound
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.clean.domain.useCases.base.NashmiApplication
import com.mnasat.nashmi.courier.presentation.utiles.FlashlightUtil
import com.mnasat.nashmi.courier.presentation.utiles.SoundUtils
import timber.log.Timber

object AssigningSound {
    private var ringTone: Ringtone? = null
    private var orderId: String? = null

    init {
        val notificationSound = Uri.parse(SoundUtils.uriString + R.raw.force_assigning)
        ringTone = RingtoneManager.getRingtone(NashmiApplication.context, notificationSound)
    }

    fun play(id: String?) {
        Timber.e("AssigningSound play id:$id")

        this.orderId = id
        ringTone?.play()
        FlashlightUtil.open()
    }

    fun play(id: String? , sound: String) {
        Timber.e("AssigningSound , id:$id play sound:$sound")
        if(sound == "force_assigning"){
            this.orderId = id
            ringTone?.play()
            FlashlightUtil.open()
        }
    }

    fun stop(id: String?) {
        if (orderId != id)
            return
        FlashlightUtil.close()
        ringTone?.stop()
    }
}