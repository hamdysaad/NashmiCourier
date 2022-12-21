package base.shgardi.basestructure.presentation.finance.moneytransfer

import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import base.shgardi.basestructure.R
import base.shgardi.basestructure.app_base.toolbar.BackToolbarFragment
import base.shgardi.basestructure.applyTextColor
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.databinding.FragmentVerifyMoneyTransferBinding
import base.shgardi.basestructure.presentation.finance.moneytransfer.listeners.VerifyMoneyTransferListener
import base.shgardi.basestructure.presentation.finance.moneytransfer.viewModels.VerifyTransferMoneyViewModel
import base.shgardi.basestructure.utils.backToPreviousScreen
import base.shgardi.basestructure.utils.navigateSafe
import dagger.hilt.android.AndroidEntryPoint
import io.intercom.android.sdk.utilities.SimpleTextWatcher
import java.util.*
import java.util.concurrent.TimeUnit

@AndroidEntryPoint
class VerifyTransferMoneyFragment : BackToolbarFragment<FragmentVerifyMoneyTransferBinding>(),
    VerifyMoneyTransferListener {
    override val layoutRes: Int
        get() = R.layout.fragment_verify_money_transfer
    val args: VerifyTransferMoneyFragmentArgs by navArgs()
    var codeWatcher: SimpleTextWatcher? = null

    private var countDownTimer: CountDownTimer? = null
    val viewModel by viewModels<VerifyTransferMoneyViewModel>()
    override fun initUI(savedInstanceState: Bundle?) {
        viewModel.request = args.walletTransferRequest
        binding.listener = this

        codeWatcher = object : SimpleTextWatcher() {
            override fun afterTextChanged(s: Editable) {
                binding.btnVerifyConfirm.isEnabled = (s.isNotEmpty() && s.length == 6)
            }
        }
        binding.watcher = codeWatcher
        observeEvent()
        countDownTimer()
    }

    private fun observeEvent() {
        lifecycleScope.launchWhenResumed {
            viewModel.confirmTransferFlowState.collect {
                when (it.status) {
                    Status.SUCCESS -> {
                        hideDialogLoading()
                        openStatusDialog(Status.SUCCESS)
                    }
                    Status.ERROR -> {
                        hideDialogLoading()
                        showErrorMsgDialog(it.message ?: getString(R.string.anErrorOccured))
                    }
                    Status.LOADING -> showDialogLoading()
                    else -> {}
                }
            }
        }
        lifecycleScope.launchWhenResumed {
            viewModel.resendOtpFlowState.collect {
                when (it.status) {
                    Status.SUCCESS -> {
                        hideDialogLoading()
                        showSuccessMsgDialog(getString(R.string.otp_sent))
                        countDownTimer?.cancel()
                        countDownTimer()
                    }
                    Status.ERROR -> {
                        hideDialogLoading()
                        openStatusDialog(Status.ERROR)
                        countDownTimer?.cancel()
                    }
                    Status.LOADING -> showDialogLoading()
                    else -> {}
                }
            }
        }

    }


    private fun countDownTimer() {
        changeResendColor(R.color.ash_grey, false)
        countDownTimer = object : CountDownTimer(600000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val sec =
                    TimeUnit.MILLISECONDS.toSeconds(millisUntilFinished) - TimeUnit.MINUTES.toSeconds(
                        TimeUnit.MILLISECONDS.toMinutes(millisUntilFinished)
                    )
                val min = TimeUnit.MILLISECONDS.toMinutes(millisUntilFinished)
                val time = "" + String.format(Locale.ENGLISH, "%02d : %02d ", min, sec)
                if (millisUntilFinished <= 540000L)
                    changeResendColor(R.color.outrageous_orange, true)
                binding.tvTimerVerify.text = time
            }

            override fun onFinish() {
                changeResendColor(R.color.outrageous_orange, true)
            }

        }.start()
    }

    private fun changeResendColor(color: Int, isEnabled: Boolean) {
        binding.tvResend.applyTextColor(color)
        binding.view.setBackgroundResource(color)
        binding.tvResend.isEnabled = isEnabled

    }

    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
    }


    override fun onResendClicked() {
        viewModel.resendOtp()
    }

    override fun onBtnConfirmClicked() {
        viewModel.confirmTransfer(binding.etCode.text.toString().trim())
    }

    private fun openStatusDialog(status: Status) {
        viewModel.request.status = status
        navigateSafe(
            VerifyTransferMoneyFragmentDirections.actionVerifyCodeEmailTransferMoneyFragmentToTransferStatusDialog(
                viewModel.request
            )
        )

    }

    override val title: String
        get() = getString(R.string.transfer_verification_code)

    override fun onStartIconClick() {
        backToPreviousScreen()
    }

}