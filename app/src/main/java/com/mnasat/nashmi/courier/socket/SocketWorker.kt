package com.mnasat.nashmi.courier.socket


import android.content.Context
import android.util.Log
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.mnasat.nashmi.courier.presentation.utiles.UpdateDriverLocationSingle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SocketWorker(context: Context, params: WorkerParameters) : Worker(context, params) {

    override fun doWork(): Result {
        // Perform your background task here
        // ...

        updateLocation()
        // Indicate the success or failure of the task
        return Result.success()
    }

    private fun updateLocation() {
        CoroutineScope(Dispatchers.IO).launch {
            while (true) {
                delay(UpdateDriverLocationSingle.DELAY_TIME)
                Log.e("updateLocationBG", "updateLocationBG from worker")
            }
        }
    }
}