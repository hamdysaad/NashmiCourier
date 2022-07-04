package com.mnasat.nashmi.courier.presentation.authentication.suspension

import android.annotation.SuppressLint
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.CountDownTimer
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import base.shgardi.basestructure.presentation.authentication.suspention.TempSuspendedActivity
import com.mnasat.nashmi.courier.databinding.DialogTempSuspendedBinding

class TempSuspensionDialogWrapper private constructor() {

    private var dialog: Dialog? = null
    private var binding: DialogTempSuspendedBinding? = null
    private var timer: CountDownTimer? = null


    @Synchronized
    fun showDialog(
        context: Context,
        reason: String,
        suspensionTime: Long,
        onContactUsClicked: () -> Unit,
        onTimerFinished: () -> Unit,
        onDismiss: () -> Unit = {}
    ) {
        Log.i(TAG, "showDialog: SHOW DIALOG fun")

        if (dialog?.isShowing == true)
            return

        binding = DialogTempSuspendedBinding.inflate(
            LayoutInflater.from(context),
            null,
            false
        )

        Log.i(TAG, "showDialog: SHOW DIALOG false")
        dialog = Dialog(context).apply {
            setContentView(binding!!.root)
            window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            window?.setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setCancelable(false)
            setCanceledOnTouchOutside(false)

            show()

            setOnDismissListener {
                timer?.cancel()
                onDismiss.invoke()
            }
        }
        startTimer(suspensionTime, onTimerFinished)

        binding?.let {
            it.tvReason.text = reason
            it.btnDone.setOnClickListener {
                dismiss()
            }

            it.btnContactUs.setOnClickListener {
                dismiss()
                onContactUsClicked.invoke()
            }
        }
    }

    @Synchronized
    fun dismiss() {
        try {
            if (dialog?.isShowing == true) {
                timer?.cancel()
                dialog?.dismiss()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun startTimer(suspensionTime: Long, onTimerFinished: () -> Unit) {
        timer = object : CountDownTimer(suspensionTime, 1000 * 60L) {
            @SuppressLint("SetTextI18n")
            override fun onTick(p0: Long) {
                var time = p0

                val days = (time / TempSuspendedActivity.DAYS_FACTOR)
                time -= (days * TempSuspendedActivity.DAYS_FACTOR)
                val hours = time / TempSuspendedActivity.HOURS_FACTOR
                time -= (hours * TempSuspendedActivity.HOURS_FACTOR)
                val minutes = time / TempSuspendedActivity.MINUTES_FACTOR


                binding?.let {
                    if (days < 10) {
                        it.tvTimerDayNum.text = "0$days"
                    } else {
                        it.tvTimerDayNum.text = days.toString()
                    }

                    if (hours < 10) {
                        it.tvTimerHourNum.text = "0$hours"
                    } else {
                        it.tvTimerHourNum.text = hours.toString()
                    }

                    if (minutes < 10) {
                        it.tvTimerMinuteNum.text = "0$minutes"
                    } else {
                        it.tvTimerMinuteNum.text = minutes.toString()
                    }
                }
            }

            override fun onFinish() {
                dismiss()
                onTimerFinished.invoke()
            }

        }.start()
    }


    companion object {
        private const val TAG = "TempSuspensionDialogWra"
        private var instance: TempSuspensionDialogWrapper? = null

        @Synchronized
        fun getInstance(): TempSuspensionDialogWrapper {
            if (instance == null)
                instance = TempSuspensionDialogWrapper()

            return instance!!
        }
    }

}