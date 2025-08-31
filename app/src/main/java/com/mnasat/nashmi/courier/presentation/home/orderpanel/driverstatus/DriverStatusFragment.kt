package com.mnasat.nashmi.courier.presentation.home.orderpanel.driverstatus

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import base.coreresource.BaseStrings
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentDriverStatusBinding
import com.mnasat.nashmi.courier.presentation.home.main.MainActivity
import com.mnasat.nashmi.courier.presentation.home.orderpanel.DriverStatusUiState
import com.mnasat.nashmi.courier.presentation.home.orderpanel.OrderPanelViewModel
import com.shgardi.authentication.presentation.suspention.TempSuspendedActivity
import com.shgardi.basecore.presentation.bases.BaseFragment
import com.shgardi.network.Status
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@AndroidEntryPoint
class DriverStatusFragment : BaseFragment<FragmentDriverStatusBinding>() {

    override val layoutRes: Int
        get() = R.layout.fragment_driver_status

    private val viewModel: DriverStatusViewModel by viewModels()

    override fun initUI(savedInstanceState: Bundle?) {
        initDriverStatusState()
        initOfflineToggle()
    }


    private fun initDriverStatusState() {
        lifecycleScope.launchWhenResumed {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.driverStatus.collectLatest {
                    if (it.status == Status.SUCCESS) {
                        onDriverStatusChanged(it.data)
                    }
                }
            }
        }
    }

    private fun onDriverStatusChanged(driverStatus: DriverStatusUiState.DriverStatus?) {
        driverStatus ?: return
        val isOn = driverStatus.isOn
        enableOfflineToggle(driverStatus.enabled)
        setOfflineToggle(isOn)
        updateNotConnectedText(isOn, driverStatus.enabled)
        stopTimer()
        if (driverStatus.isTempSuspended) prepareTimer(driverStatus.suspensionTime)
    }

    private fun updateNotConnectedText(isOnline: Boolean, enabled: Boolean) {
        val textRes = when {
            isOnline && enabled.not() -> R.string.you_cant_do_that
            isOnline -> R.string.ready_for_receive_orders
            else -> R.string.you_cant_receive_orders
        }
        updateConnectionStatusText(getString(textRes))
    }

    private fun initOfflineToggle() {
        binding.toggleSwitch.setOnToggledListener { _, b ->
            onOfflineToggled(b)
        }
    }

    private fun onOfflineToggled(b: Boolean) {
        lifecycleScope.launchWhenResumed {
            viewModel.changeDriverStatus(b).collectLatest {
                when (it.status) {
                    Status.LOADING -> {
                        showDialogLoading()
                    }

                    Status.SUCCESS -> {
                        hideDialogLoading()
                    }

                    else -> {
                        hideDialogLoading()
                        showErrorMsgDialog(it.getErrorMessage(requireContext()))
                    }
                }
            }
        }
    }

    private fun setOfflineToggle(isOn: Boolean) {
        binding.toggleSwitch.run {
            this.isOn = isOn
            colorDisabled = if (isOn) colorOn else colorOff
        }
    }

    private fun enableOfflineToggle(enabled: Boolean) {
        binding.toggleSwitch.isEnabled = enabled
    }

    private fun prepareTimer(time: Long) {
        binding.tvTimer.isVisible = true
        if (time > 0) startTimer(time)
    }

    private fun stopTimer() {
        hideTimerView()
        timer?.cancel()
    }

    private fun hideTimerView() {
        binding.tvTimer.isVisible = false
    }


    private var timer: CountDownTimer? = null

    private fun startTimer(suspensionTime: Long) {
        timer?.cancel()
        timer = object : CountDownTimer(suspensionTime, 1000 * 60L) {
            @SuppressLint("SetTextI18n")
            override fun onTick(p0: Long) {
                var time = p0

                val days = (time / TempSuspendedActivity.DAYS_FACTOR)
                time -= (days * TempSuspendedActivity.DAYS_FACTOR)
                val hours = time / TempSuspendedActivity.HOURS_FACTOR
                time -= (hours * TempSuspendedActivity.HOURS_FACTOR)
                val minutes = time / TempSuspendedActivity.MINUTES_FACTOR

                val str = StringBuilder()

                if (days < 10) str.append("0")
                str.append(days.toString()).append(getString(BaseStrings.day)).append(":")

                if (hours < 10) str.append("0")
                str.append(hours.toString()).append(getString(BaseStrings.hour)).append(":")

                if (minutes < 10) str.append("0")
                str.append(minutes.toString()).append(getString(BaseStrings.minute))

                binding.tvTimer.text = str.toString()
            }

            override fun onFinish() {
                hideTimerView()
                onTimerFinished()
            }

        }.start()
    }

    private fun updateConnectionStatusText(text: String) {
        //Using mutex to protect changing in User status from multiple coroutines
        val mutex = Mutex()
        lifecycleScope.launch {
            mutex.withLock {
                binding.tvNotConnected.text = text
            }
        }
    }


    private fun onTimerFinished() {
        requireContext().sendBroadcast(Intent(MainActivity.ON_SUSPENSION_TIME_FINISHED))
    }

    override fun onDestroy() {
        super.onDestroy()
        timer?.cancel()
    }
}