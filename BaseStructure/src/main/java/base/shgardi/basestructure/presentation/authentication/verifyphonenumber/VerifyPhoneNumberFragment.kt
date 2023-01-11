package base.shgardi.basestructure.presentation.authentication.verifyphonenumber

import android.annotation.SuppressLint
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import base.shgardi.basestructure.R
import base.shgardi.basestructure.data.identity.models.LoginResult
import base.shgardi.basestructure.databinding.FragmentVerifyPhoneNumberBinding
import base.shgardi.basestructure.presentation.authentication.AuthScreenName
import base.shgardi.basestructure.presentation.authentication.BaseAuthenticationFragment
import base.shgardi.basestructure.utils.ClickUtils
import base.shgardi.basestructure.utils.doToast
import base.shgardi.basestructure.utils.isInternetConnected
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import dagger.hilt.android.AndroidEntryPoint
import io.intercom.android.sdk.utilities.SimpleTextWatcher
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

@AndroidEntryPoint
open class VerifyPhoneNumberFragment :
    BaseAuthenticationFragment<FragmentVerifyPhoneNumberBinding>(), VerifyPhoneNumberInterface {

    override val layoutRes: Int
        get() = R.layout.fragment_verify_phone_number

    override val authScreenName: AuthScreenName
        get() = AuthScreenName.VerifyPhoneNumber

    private val viewModel by viewModels<VerifyPhoneNumberViewModel>()

    private var cTimer: CountDownTimer? = null

    private val auth = FirebaseAuth.getInstance()
    protected val args: VerifyPhoneNumberFragmentArgs by navArgs()


    private val codeWatcher = object : SimpleTextWatcher() {
        override fun afterTextChanged(p0: Editable) {
            if (p0.isNotEmpty() && p0.length == 6) {
                verify(p0.toString())
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val phone = args.mobileNumber
        val usingFireBase = args.isFirebase
        if (phone.isEmpty()) {
            doToast(
                context = this.requireContext(),
                message = getString(R.string.anErrorOccured)
            )
            findNavController().popBackStack()
            return
        }
        viewModel.init(
            VerificationInfo(
                phoneNumber = phone,
                userType = userType(),
                smsType = args.smsType.type!!,
                isUsingFirebase = usingFireBase,
                verificationId = savedInstanceState?.getString(FIREBASE_VERIFICATION_ID, "") ?: ""
            )
        )

        super.onCreate(savedInstanceState)
    }

    override fun initUI(savedInstanceState: Bundle?) {
        binding.viewInterface = this
        binding.codeWatcher = codeWatcher


        with(binding) {
            binding.etConfirmCode.requestFocus()

            binding.viewResend.visibility = View.GONE

            binding.textviewSendVerivicationCode.text = String.format(
                getString(R.string.send_verfication_code_on),
                viewModel.info.phoneNumber
            )
        }

        observe()

        if (viewModel.isUsingFirebase())
            resend()
        else triggerCountDownTimer()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(FIREBASE_VERIFICATION_ID, viewModel.info.verificationId)
    }

    fun observe() {
        observeUiState()
        observeEvents()
    }

    @SuppressLint("UnsafeRepeatOnLifecycleDetector")
    private fun observeUiState() {
        //Observe loading state
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.map { it.isLoading }.distinctUntilChanged().collectLatest {
                    if (it) showDialogLoading()
                    else hideDialogLoading()
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    when {
                        state.isError -> {
                            state.errorMessage?.let {
                                toast(it)
                            } ?: toast(getString(state.errorResId))
                        }
                        state.isCodeSent -> {
                            toast(getString(R.string.enter_verification_code))
                        }
                        state.isVerified -> {
                            onVerificationSuccess()
                        }
                        state.isLoggedIn -> {
                            state.loginResult?.let {
                                onLoginSuccess(it)
                            }
                        }
                    }
                }
            }
        }
    }

    open fun onVerificationSuccess() {
        viewModel.login()
    }

    open fun onLoginSuccess(loginResult: LoginResult) {

        if (args.from == AuthScreenName.LoginWithPassword) {
            viewModel.loadUserProfile()
            findNavController().navigate(VerifyPhoneNumberFragmentDirections.actionVerifyPhoneNumberToResetPasswordFragment())
            return
        }

        if (args.from == AuthScreenName.VerifyAccount) {
            if (!loginResult.isComplete) {
                doWhenUserType(user = {
                    findNavController().navigate(VerifyPhoneNumberFragmentDirections.actionVerifyPhoneNumberToUserCompleteProfile())
                }, courier = {
                    findNavController().navigate(VerifyPhoneNumberFragmentDirections.actionVerifyPhoneNumberToCourierCompleteProfileFragment())
                })
                return
            } else if (loginResult.hasPassword.not()) {
                findNavController().navigate(VerifyPhoneNumberFragmentDirections.actionVerifyPhoneNumberToCreateNewPassword())
                return
            }

            //Should never happen
            findNavController().popBackStack()
        }
    }


    private fun observeEvents() {
        viewModel.event.observe(this) {
            it.getContentIfNotHandled()?.let { event ->
                when (event) {
                    is VerifyPhoneNumberEvent.ShakeCodeEditText -> {
                        YoYo.with(Techniques.Shake).duration(500)
                            .playOn(binding.layoutCode)
                    }
                    is VerifyPhoneNumberEvent.TriggerTimer -> {
                        triggerCountDownTimer()
                    }
                    is VerifyPhoneNumberEvent.SendCodeByFirebase -> resendWithFirebase(event.phoneNumber)
                    is VerifyPhoneNumberEvent.VerifyPhoneNumber -> verifyPhoneNumber(
                        event.code,
                        event.verificationId
                    )
                }
            }
        }
    }

    private fun triggerCountDownTimer() {
        binding.viewResend.visibility = View.GONE
        binding.layoutWaitToResned.visibility = View.VISIBLE
        cTimer = object : CountDownTimer(60000, 1000) {
            @SuppressLint("SetTextI18n")
            override fun onTick(millisUntilFinished: Long) {
                binding.tvTimer.text = "00:" + millisUntilFinished / 1000
            }

            override fun onFinish() {
                binding.viewResend.visibility = View.VISIBLE
                binding.tvIfDidnotGetCode.visibility = View.VISIBLE
//                binding.layoutWaitToResned.visibility = View.GONE
            }
        }.start()
    }

    private fun resendWithFirebase(phoneNumber: String) {
        PhoneAuthProvider.verifyPhoneNumber(
            PhoneAuthOptions
                .newBuilder(FirebaseAuth.getInstance())
                .setPhoneNumber(phoneNumber)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(this.requireActivity())
                .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                    override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                        verifyPhoneNumber(credential)
                    }

                    override fun onVerificationFailed(p0: FirebaseException) {
                        p0.printStackTrace()
                        viewModel.triggerErrorMessage(p0.localizedMessage)
                    }

                    override fun onCodeSent(
                        verificationId: String,
                        token: PhoneAuthProvider.ForceResendingToken
                    ) {
                        super.onCodeSent(verificationId, token)
                        viewModel.whenCodeSentByFirebase(verificationId)
                    }
                }).build()
        )
    }

    private fun verifyPhoneNumber(credential: PhoneAuthCredential) {
        auth.signInWithCredential(credential).addOnSuccessListener {
            viewModel.whenVerifiedByFirebase()
        }.addOnFailureListener {
            it.printStackTrace()
            viewModel.triggerErrorMessage(it.localizedMessage)
        }
    }

    private fun verifyPhoneNumber(code: String, verificationId: String) {
        if (verificationId.isEmpty()) {
            toast("Unknown error occurred, please click resend")
            return
        }

        val credential =
            PhoneAuthProvider.getCredential(verificationId, code)
        verifyPhoneNumber(credential)
    }

    override fun onDestroy() {
        cTimer?.cancel()
        super.onDestroy()
    }

    private fun verify(code: String) {
        if (!isInternetConnected(requireContext())) {
            toast(getString(R.string.no_internet_connection))
            return
        }
        viewModel.verify(code)
    }

    override fun onBackBtnClicked() {
        findNavController().popBackStack()
    }

    override fun onContinueBtnClicked() {
        ClickUtils.canClick {
            val code = binding.etConfirmCode.text.toString()
            verify(code)
        }
    }

    override fun onResendBtnClicked() {
        ClickUtils.canClick {
            resend()
        }
    }

    private fun resend() {
        if (!isInternetConnected(requireContext())) {
            toast(getString(R.string.no_internet_connection))
            return
        }
        viewModel.resend()
    }

    companion object {
        private const val FIREBASE_VERIFICATION_ID = "firebaseVerificationId"
    }

}