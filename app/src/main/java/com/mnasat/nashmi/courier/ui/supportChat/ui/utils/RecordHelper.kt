package com.mnasat.nashmi.courier.ui.supportChat.ui.utils

import android.Manifest
import android.app.Activity
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.util.Log
import androidx.core.app.ActivityCompat
import java.io.IOException

object RecordHelper {

    const val LOG_TAG = "AudioRecordTest"
    const val REQUEST_RECORD_AUDIO_PERMISSION = 200

    var fileName: String = ""
    var recorder: MediaRecorder? = null
    var player: MediaPlayer? = null
    var permissionToRecordAccepted = false
    var permissions: Array<String> = arrayOf(Manifest.permission.RECORD_AUDIO)
    var mStartRecording = true
    var mStartPlaying = true

    fun init(activity: Activity) {
        // Record to the external cache directory for visibility
        fileName = "${activity!!.externalCacheDir!!.absolutePath}/audiorecordtest.mp3"
        ActivityCompat.requestPermissions(activity, permissions, REQUEST_RECORD_AUDIO_PERMISSION)

    }

    fun startPlaying(url: String) {
        player = MediaPlayer().apply {
            try {
                setAudioStreamType(AudioManager.STREAM_MUSIC)
                setDataSource(url)
                prepare()
                start()
            } catch (e: IOException) {
                Log.e(LOG_TAG, "prepare() failed")
            }
        }
    }

    fun stopPlaying() {
        player?.release()
        player = null
    }

    fun pausePlaying() {
        player?.pause()
    }

    fun startRecording() {
        recorder = MediaRecorder().apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.DEFAULT)
            setOutputFile(fileName)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)

            try {
                prepare()
                start()
            } catch (e: IOException) {
                Log.e(LOG_TAG, "prepare() failed")
            }

        }
    }

    fun stopRecording() {
        recorder?.apply {
            try {
                stop()
                release()
            } catch (e: Exception) {
            }

        }
        recorder = null
    }

}