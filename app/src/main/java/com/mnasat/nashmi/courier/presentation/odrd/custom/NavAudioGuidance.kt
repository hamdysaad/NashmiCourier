package com.mnasat.nashmi.courier.presentation.odrd.custom

import android.content.Context
import android.graphics.drawable.Drawable
import androidx.appcompat.content.res.AppCompatResources
import com.google.android.libraries.navigation.Navigator
import com.mnasat.nashmi.courier.R
import kotlinx.coroutines.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NavAudioGuidance @Inject constructor(
    private val odrdManager: OdrdManager,
) {

    private var isEnabled = true

    fun enableAudioGuidance() {
        this.isEnabled = true
        odrdManager.mNavigator?.setAudioGuidance(Navigator.AudioGuidance.VOICE_ALERTS_AND_GUIDANCE)

    }

    fun disableAudioGuidance() {
        this.isEnabled = false
        odrdManager.mNavigator?.setAudioGuidance(Navigator.AudioGuidance.SILENT)
    }


    fun flip() {
        if (isEnabled)
            disableAudioGuidance()
        else
            enableAudioGuidance()
    }

    fun getIcon(context: Context): Drawable? {

        val res = if (isEnabled)
            R.drawable.ic_navigation_sound_black
        else
            R.drawable.ic_navigation_muted

        return AppCompatResources.getDrawable(context, res)
    }

    fun stopGuidance() {
        CoroutineScope(Dispatchers.IO).launch {
            delay(10 * 1000)
            odrdManager.mNavigator?.stopGuidance()
        }

    }
}