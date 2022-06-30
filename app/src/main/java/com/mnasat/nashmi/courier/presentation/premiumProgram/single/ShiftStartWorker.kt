package com.mnasat.nashmi.courier.presentation.premiumProgram.single

import android.content.Context
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.google.gson.Gson
import com.mnasat.nashmi.courier.base.NashmiApplication
import com.mnasat.nashmi.courier.presentation.assigning.AssigningLog
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto.RunningShift
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.core.KoinComponent
import org.koin.core.inject
import java.lang.Exception
import java.util.concurrent.TimeUnit


class ShiftStartWorker(
    val context: Context,
    workerParams: WorkerParameters,
) : Worker(context, workerParams), KoinComponent {

    override fun doWork(): Result {
        AssigningLog.str("doWork()")
        CoroutineScope(Dispatchers.IO).launch {
            RunningShiftSingle.refreshActiveShifts()
            delay(3000)
            RunningShiftSingle.runningShiftLD.value?.let {
                ShiftStartNotification.withShift(it).push()
            }
        }
        return Result.success()
    }

    companion object {
        private const val WORK_TAG: String = "ShiftStartWorker"
        fun schedule(initialDelay: Long) {
            AssigningLog.str("schedule after ${initialDelay / 1000} second")
            if (initialDelay < 0)
                return

            val work =
                OneTimeWorkRequestBuilder<ShiftStartWorker>()
                    .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
                    .addTag(WORK_TAG)
                    .build()

            WorkManager.getInstance(NashmiApplication.context).apply {
                cancelAllWorkByTag(WORK_TAG)
                enqueue(work)
            }
        }
    }

}

