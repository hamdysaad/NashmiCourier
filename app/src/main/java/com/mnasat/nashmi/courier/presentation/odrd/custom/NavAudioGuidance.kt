//package com.mnasat.nashmi.courier.presentation.odrd.custom
//
//import android.content.Context
//import android.graphics.drawable.Drawable
//import androidx.appcompat.content.res.AppCompatResources
//import com.mnasat.nashmi.courier.R
//import kotlinx.coroutines.*
//import javax.inject.Inject
//
//class NavAudioGuidance @Inject constructor(
//    private val odrdManager: OdrdManager,
//) {
//
//    private var isActive = SoundPref.read()
//
//
//    private fun enableAudioGuidance() {
//        this.isActive = true
//        unMute()
//    }
//
//    private fun unMute() {
////        odrdManager.mNavigator?.setAudioGuidance(Navigator.AudioGuidance.VOICE_ALERTS_AND_GUIDANCE)
//
//    }
//
//    private fun disableAudioGuidance() {
//        this.isActive = false
//        mute()
//    }
//
//
//    fun flip() {
//        if (isActive)
//            disableAudioGuidance()
//        else
//            enableAudioGuidance()
//        SoundPref.save(isActive)
//    }
//
//    fun mute() {
////        odrdManager.mNavigator?.setAudioGuidance(Navigator.AudioGuidance.SILENT)
//    }
//
//    fun setNavSound() {
//        if (isActive)
//            enableAudioGuidance()
//        else
//            disableAudioGuidance()
//    }
//
//    fun getIcon(context: Context): Drawable? {
//
//        val res = if (isActive)
//            R.drawable.ic_navigation_sound_black
//        else
//            R.drawable.ic_navigation_muted
//
//        return AppCompatResources.getDrawable(context, res)
//    }
//
//    fun stopGuidance() {
//        CoroutineScope(Dispatchers.IO).launch {
//            delay(10 * 1000)
//            odrdManager.mNavigator?.stopGuidance()
//        }
//
//    }
//
//    fun clear()
//    {
//        isActive=true
//    }
//}