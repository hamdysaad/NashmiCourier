package com.mnasat.nashmi.courier.presentation.premiumProgram.single

import android.content.Context
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.mnasat.nashmi.courier.base.NashmiApplication
import java.util.concurrent.TimeUnit


class ShiftScheduleWorker(
    val context: Context,
    workerParams: WorkerParameters
) : Worker(context, workerParams) {


    override fun doWork(): Result {

        PremiumShiftNotification.push()

        return Result.success()
    }

    companion object {
        private const val WORK_TAG: String = "workTag"
        fun schedule(initialDelay: Long) {
            val work =
                OneTimeWorkRequestBuilder<ShiftScheduleWorker>()
                    .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
                    .addTag(WORK_TAG)
                    .build()

            WorkManager.getInstance(NashmiApplication.context).enqueue(work)
        }
    }

}

