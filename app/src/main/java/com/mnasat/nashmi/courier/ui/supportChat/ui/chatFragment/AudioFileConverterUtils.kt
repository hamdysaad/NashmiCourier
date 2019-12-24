/*
package com.mnasat.nashmi.courier.ui.supportChat.ui.chatFragment

import android.app.Activity
import android.util.Log
import cafe.adriel.androidaudioconverter.AndroidAudioConverter
import cafe.adriel.androidaudioconverter.callback.IConvertCallback
import cafe.adriel.androidaudioconverter.model.AudioFormat
import java.io.File

fun fileConverter(activity: Activity , voiceRecorderDelegate: VoiceRecorderDelegate) {
//    val mp3File = File(Environment.getExternalStorageDirectory().absolutePath, fileName)
    val mp3File = File(activity!!.externalCacheDir.absolutePath, "/audiorecordtest.mp3")
    val callback = object : IConvertCallback {
        override fun onSuccess(convertedFile: File) {
            Log.d("Audio file converter","Converted successfully")
            voiceRecorderDelegate.onFileConverted(convertedFile)
        }

        override fun onFailure(error: Exception) {
            // Oops! Something went wrong.
            Log.d("Audio file converter","Exception")
            error.printStackTrace()
        }
    }
    AndroidAudioConverter.with(activity)
            // Your current audio file
            .setFile(mp3File)

           // Your desired audio format
            .setFormat(AudioFormat.WAV)

          // An callback to know when conversion is finished
            .setCallback(callback)

         // Start conversion
            .convert()
}
*/
