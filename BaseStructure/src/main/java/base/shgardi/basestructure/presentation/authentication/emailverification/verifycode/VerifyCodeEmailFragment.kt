package base.shgardi.basestructure.presentation.authentication.emailverification.verifycode

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import android.text.Html
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import base.shgardi.basestructure.R
import base.shgardi.basestructure.databinding.FragmentVerifyCodeEmailBinding
import base.shgardi.basestructure.presentation.authentication.emailverification.BaseVerifyEmailFragment
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import dagger.hilt.android.AndroidEntryPoint
import io.intercom.android.sdk.utilities.SimpleTextWatcher
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@AndroidEntryPoint
class VerifyCodeEmailFragment : BaseVerifyEmailFragment<FragmentVerifyCodeEmailBinding>(),
    VerifyCodeEmailListener {
    override val layoutRes: Int
        get() = R.layout.fragment_verify_code_email

    var codeWatcher: SimpleTextWatcher? = null

    private var timer: CountDownTimer? = null
    val viewModel by viewModels<VerifyCodeEmailViewModel>()
    val args: VerifyCodeEmailFragmentArgs by navArgs()

    override fun initUI(savedInstanceState: Bundle?) {
        binding.etCode.hint =
            Html.fromHtml("<u>1</u> <u>2</u> <u>3</u> <u>4</u> <u>5</u> <u>6</u>") as Editable?

        binding.tvPls.text = getString(R.string.pls_check_email, args.email)

        binding.listener = this

        codeWatcher = object : SimpleTextWatcher() {
            override fun afterTextChanged(s: Editable) {
                binding.btnVerifyConfirm.isEnabled = (s.isNotEmpty() && s.length == 6)
            }
        }
        binding.watcher = codeWatcher
        countDownTimer()
        observeEvent()
        observeUi()
    }

    private fun observeEvent() {
        viewModel.event.observe(this) {
            it?.getContentIfNotHandled()?.let { event ->
                when (event) {
                    is VerifyCodeEmailEvent.ShakeCodeEditText -> {
                        YoYo.with(Techniques.Shake).duration(500).playOn(binding.etCode)
                    }
                }
            }
        }
    }

    private fun observeUi() {
        // observe loading state
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.map { it.isLoading }
                    .distinctUntilChanged().collect {
                        if (it) showDialogLoading()
                        else hideDialogLoading()
                    }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collectLatest {
                    if (it.isError) {
                        it.errorMessage?.let { msg -> toast(msg) }
                            ?: toast(getString(it.errorResId))
                    }
                }
            }
        }

        // observe success and error states
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    if (state.isCodeVerified) {
                        toast(getString(R.string.account_validated))
                        requireVerifyEmailActivity().closeVerifyEmailActivity()
                    }
                }
            }
        }
    }

    private fun resend() {
        countDownTimer()
        viewModel.resendEmail(args.email)
    }

    @SuppressLint("ResourceAsColor")
    private fun countDownTimer() {
        binding.tvResend.setTextColor(Color.parseColor("#ADADAD"))
        binding.view.setBackgroundResource(R.color.ash_grey)
        binding.tvResend.isEnabled = false
        timer = object : CountDownTimer(60000, 1000) {
            @SuppressLint("SetTextI18n")
            override fun onTick(p0: Long) {
                binding.tvTimerVerify.text = "00:" + p0 / 1000
            }

            override fun onFinish() {
                binding.tvResend.setTextColor(Color.parseColor("#FF6A46"))
                binding.view.setBackgroundResource(R.color.outrageous_orange)
                binding.tvResend.isEnabled = true

            }

        }.start()
    }

    override fun onDestroy() {
        super.onDestroy()
        timer?.cancel()
    }


    override fun onBackClicked() {
        findNavController().popBackStack()
    }

    override fun onResendClicked() {
        binding.tvResend.setOnClickListener {
            resend()
        }
    }

    override fun onBtnConfirmClicked() {
        binding.btnVerifyConfirm.setOnClickListener {
            val code = binding.etCode.text.toString().trim()
            viewModel.verifyEmailCode(code)
        }
    }

}