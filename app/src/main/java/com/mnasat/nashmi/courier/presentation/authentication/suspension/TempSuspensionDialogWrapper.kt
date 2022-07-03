package com.mnasat.nashmi.courier.presentation.authentication.suspension

import android.annotation.SuppressLint
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.view.ViewGroup
import base.shgardi.basestructure.presentation.authentication.suspention.TempSuspendedActivity
import com.mnasat.nashmi.courier.clean.presentation.order_process.handlers.NavigationHandler
import com.mnasat.nashmi.courier.databinding.DialogTempSuspendedBinding

class TempSuspensionDialogWrapper(context: Context) {

    private var isExecuted: Boolean = false
    private val dialog = Dialog(context)
    private val binding = DialogTempSuspendedBinding.inflate(
        LayoutInflater.from(context),
        null,
        false
    )

    private var timer: CountDownTimer? = null

    init {
        dialog.setContentView(binding.root)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    @Synchronized
    fun showDialog(
        reason: String,
        suspensionTime: Long,
        onContactUsClicked: () -> Unit,
        onTimerFinished: () -> Unit,
        onDismiss: () -> Unit = {}
    ) {

        if (!isExecuted) {
            isExecuted = true
            startTimer(suspensionTime, onTimerFinished)
            if (!dialog.isShowing)
                dialog.show()
        }

        binding.tvReason.text = reason
        binding.btnDone.setOnClickListener {
            dismiss()
        }
        binding.btnContactUs.setOnClickListener {
            dismiss()
            onContactUsClicked.invoke()
        }

        dialog.setOnDismissListener {
            timer?.cancel()
            onDismiss.invoke()
        }
    }

    @Synchronized
    private fun dismiss() {
        if (dialog.isShowing) {
            timer?.cancel()
            dialog.dismiss()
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

                if (days < 10) {
                    binding.tvTimerDayNum.text = "0$days"
                } else {
                    binding.tvTimerDayNum.text = days.toString()
                }

                if (hours < 10) {
                    binding.tvTimerHourNum.text = "0$hours"
                } else {
                    binding.tvTimerHourNum.text = hours.toString()
                }

                if (minutes < 10) {
                    binding.tvTimerMinuteNum.text = "0$minutes"
                } else {
                    binding.tvTimerMinuteNum.text = minutes.toString()
                }
            }

            override fun onFinish() {
                dismiss()
                onTimerFinished.invoke()
            }

        }.start()
    }

}