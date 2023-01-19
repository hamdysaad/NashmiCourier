package com.mnasat.nashmi.courier.presentation.utiles

import android.content.Context
import android.graphics.Camera
import android.hardware.camera2.CameraAccessException
import android.hardware.camera2.CameraManager
import android.os.Build
import androidx.core.content.ContextCompat.getSystemService
import com.mnasat.nashmi.courier.clean.domain.useCases.base.NashmiApplication
import com.mnasat.nashmi.courier.presentation.assigning.AssigningLog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


object FlashlightUtil {
    var cam: Camera? = null
    var camManager: CameraManager? = null
    var cameraId: String? = null

    init {
        camManager = NashmiApplication.context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        cameraId = camManager?.cameraIdList?.firstOrNull()
    }

    fun open() {
        toggle(true)
        autoStop()
    }

    fun close() = toggle(false)


    private fun autoStop() {
        CoroutineScope(Dispatchers.IO).launch {
            delay(10000)
            close()
        }
    }

    private fun toggle(on: Boolean) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                cameraId?.let { camManager?.setTorchMode(it, on) }
            }
        } catch (e: CameraAccessException) {
            e.printStackTrace();
        }
    }
}