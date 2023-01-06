package base.shgardi.basestructure.presentation.authentication.suspention

import android.annotation.SuppressLint
import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import base.shgardi.basestructure.R
import base.shgardi.basestructure.app_base.AppBaseActivity
import base.shgardi.basestructure.databinding.ActivityTempSuspendedBinding

abstract class TempSuspendedActivity : AppBaseActivity<ActivityTempSuspendedBinding>(),
    TempSuspendedInterface {
    private var timer: CountDownTimer? = null
    private var time: Long = 0
    override val layoutRes: Int
        get() = R.layout.activity_temp_suspended

    var isLoggedIn: Boolean = false

    override fun initUI(savedInstanceState: Bundle?) {
        binding.viewInterface = this
        

        val isTemp = intent.getBooleanExtra(IS_TEMP_SUSPENDED, false)
        time = intent.getLongExtra(SUSPENDED_TIME, 0)

        if (!isTemp) {
            binding.tvTemp.setText(R.string.title_suspend)
            binding.tvTempSuspended.setText(R.string.suspended_reason)
            binding.clTimer.visibility = View.GONE
            binding.tvSuspended.visibility = View.VISIBLE
            binding.tvReasonSuspend.visibility = View.VISIBLE
            binding.tvReason.visibility = View.GONE

        }else {
            binding.tvReason.visibility = View.VISIBLE
            val reason = intent.getStringExtra(SUSPENDED_REASON)
            binding.tvReason.text = reason

            suspensionTimer()
        }
        isLoggedIn = intent.getBooleanExtra(IS_LOGGED_IN, false)
        if (isLoggedIn) {
            binding.btnDone.setText(R.string.logout)
        }
    }

    private fun suspensionTimer() {
        timer = object : CountDownTimer(time, 1000 * 60L) {
            @SuppressLint("SetTextI18n")
            override fun onTick(p0: Long) {
                var time = p0

                val days = (time / DAYS_FACTOR)
                time -= (days * DAYS_FACTOR)
                val hours = time / HOURS_FACTOR
                time -= (hours * HOURS_FACTOR)
                val minutes = time / MINUTES_FACTOR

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
                onTimerFinished()
            }

        }.start()
    }

    override fun onDestroy() {
        super.onDestroy()
        timer?.cancel()
    }

    abstract fun onTimerFinished()

    companion object {
        const val SUSPENDED_REASON = "suspended_reason"
        const val IS_TEMP_SUSPENDED = "isTempSuspended"
        const val SUSPENDED_TIME = "suspended_time"
        const val IS_LOGGED_IN = "isLoggedIn"

        const val DAYS_FACTOR = 1000 * 60 * 60 * 24
        const val HOURS_FACTOR = 1000 * 60 * 60
        const val MINUTES_FACTOR = 1000 * 60
    }

}