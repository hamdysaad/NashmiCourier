package com.mnasat.nashmi.courier.presentation.premiumProgram.single

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.google.gson.Gson
import com.mnasat.nashmi.courier.clean.domain.useCases.base.NashmiApplication
import com.mnasat.nashmi.courier.presentation.assigning.AssigningLog
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto.RunningShift
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

@HiltWorker
class ShiftNotificationWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParams: WorkerParameters,
    private val preferenceData: RunningShiftDataSource
) : Worker(context, workerParams) {


    override fun doWork(): Result {
        AssigningLog.str("doWork() ShiftNotificationWorker")
        var result = Result.success()
        CoroutineScope(Dispatchers.IO).launch {
            preferenceData.read().collect {
                try {
                    val runningShift = Gson().fromJson(it, RunningShift::class.java)
                    PremiumShiftNotification().withShift(runningShift).push()
                    AssigningLog.e(runningShift)
                } catch (ex: Exception) {
                    ex.printStackTrace()
                    result = Result.retry()
                }
            }
        }
        return result
    }

    companion object {
        private const val WORK_TAG: String = "ShiftNotificationWorker"
        fun schedule(initialDelay: Long) {
            AssigningLog.str("schedule after ShiftNotificationWorker ${initialDelay / 1000} second")
            if (initialDelay < 0)
                return

            val work =
                OneTimeWorkRequestBuilder<ShiftNotificationWorker>()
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

