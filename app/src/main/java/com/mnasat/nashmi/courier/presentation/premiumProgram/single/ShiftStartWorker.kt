package com.mnasat.nashmi.courier.presentation.premiumProgram.single

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.mnasat.nashmi.courier.clean.domain.useCases.base.NashmiApplication
import com.mnasat.nashmi.courier.presentation.assigning.AssigningLog
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit


@HiltWorker
class ShiftStartWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    private val runningShiftSingle: RunningShiftSingle,
    @Assisted workerParams: WorkerParameters,
) : Worker(context, workerParams) {

    override fun doWork(): Result {
        AssigningLog.str("doWork()")
        CoroutineScope(Dispatchers.IO).launch {
            runningShiftSingle.refreshActiveShifts()
            delay(1000)
            runningShiftSingle.refreshGetZoneDetails()
            delay(3000)
            runningShiftSingle.runningShiftLD.value?.let {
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

