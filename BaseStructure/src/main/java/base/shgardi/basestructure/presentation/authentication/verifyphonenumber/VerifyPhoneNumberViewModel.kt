package base.shgardi.basestructure.presentation.authentication.verifyphonenumber

import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.R
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.domain.usecaes.authentication.ResendVerificationSMSUseCase
import base.shgardi.basestructure.domain.usecaes.authentication.VerifySMSCodeUseCase
import base.shgardi.basestructure.domain.usecaes.authentication.login.LoginUseCase
import base.shgardi.basestructure.domain.usecaes.authentication.profile.LoadAndSaveUserProfileInBackgroundUseCase
import base.shgardi.basestructure.presentation.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject
import timber.log.Timber

@HiltViewModel
class VerifyPhoneNumberViewModel @Inject constructor(
    private val verifySMSCodeUseCase: VerifySMSCodeUseCase,
    private val resendUseCase: ResendVerificationSMSUseCase,
    private val loginUseCase: LoginUseCase,
    private val loadAndSaveUserProfileUseCase: LoadAndSaveUserProfileInBackgroundUseCase
) : BaseViewModel<VerificationUiState, VerifyPhoneNumberEvent>() {

    lateinit var info: VerificationInfo

    private var blockedByServer = false


    fun init(verificationInfo: VerificationInfo) {
        info = verificationInfo
    }

    fun verify(code: String) {
        viewModelScope.launch(exceptionHandler) {
            if (validateVerificationCode(code)) {
                triggerLoadingState()
                if (isUsingFirebase()) {
                    triggerEvent(
                        VerifyPhoneNumberEvent.VerifyPhoneNumber(
                            code,
                            info.verificationId
                        )
                    )
                } else {
                    val response = verifySMSCodeUseCase.invoke(code, info)
                    when (response.status) {
                        Status.SUCCESS -> {
                            whenVerified()
                        }
                        Status.ERROR -> {
                            triggerErrorState(response.message)
                        }
                        else -> {
                            //ignore
                        }
                    }
                }
            }
        }
    }

    fun resend() {
        viewModelScope.launch(exceptionHandler) {
            triggerLoadingState()
            if (isUsingFirebase()) {
                resendWithFirebase()
            } else {
                resendWithServer()
            }
        }
    }

    private fun validateVerificationCode(code: String?): Boolean {
        if (code.isNullOrEmpty()) {
            triggerEvent(VerifyPhoneNumberEvent.ShakeCodeEditText)
            triggerErrorState(errorResId = R.string.enter_verification_code)
            return false
        } else if (code.length < 6) {
            triggerEvent(VerifyPhoneNumberEvent.ShakeCodeEditText)
            triggerErrorState(errorResId = R.string.complete_verification_code)
            return false
        }
        return true
    }

    fun whenVerifiedByFirebase() {
        whenVerified()
    }

    fun triggerErrorMessage(localizedMessage: String?) {
        triggerErrorState(localizedMessage)
    }

    fun whenCodeSentByFirebase(
        verificationId: String
    ) {
        info = info.copy(verificationId = verificationId)
        updateUiStateWithCodeSent()
    }

    private fun resendWithServer() {
        viewModelScope.launch(exceptionHandler) {
            val it = resendUseCase.invoke(info)
            when (it.status) {
                Status.SUCCESS -> {
                    it.data?.let { data ->
                        if (data.isCodeSent)
                            updateUiStateWithCodeSent()
                        if (data.isAutoVerified) {
                            whenVerified()
                        }
                    }
                }
                Status.ERROR -> {
                    blockedByServer = true
                    Timber.i("resendWithServer: ${it.message}")
                    resendWithFirebase()
                }
                else -> {
                    //ignore
                }
            }
        }
    }

    private fun resendWithFirebase() {
        triggerEvent(VerifyPhoneNumberEvent.SendCodeByFirebase(info.phoneNumber))
    }

    fun login() {
        viewModelScope.launch(exceptionHandler) {
            triggerLoadingState()
            loginUseCase.invoke(info).collect {
                when (it.status) {
                    Status.LOADING -> {
                        triggerLoadingState()
                    }
                    Status.SUCCESS -> {
                        triggerUiState(
                            VerificationUiState(
                                isLoggedIn = true,
                                loginResult = it.data
                            )
                        )
                    }
                    else -> {
                        triggerErrorState(it.message)
                    }
                }
            }
        }
    }

    private fun whenVerified() {
        updateUiStateWithAutoVerified()
    }

    private fun updateUiStateWithCodeSent() {
        triggerEvent(VerifyPhoneNumberEvent.TriggerTimer)
        triggerUiState(VerificationUiState(isCodeSent = true))
    }

    private fun updateUiStateWithAutoVerified() {
        triggerUiState(VerificationUiState(isVerified = true))
    }

    override fun errorState(errorMessage: String?, errorResId: Int): VerificationUiState {
        return VerificationUiState(
            isError = true,
            errorMessage = errorMessage,
            errorResId = errorResId
        )
    }

    fun isUsingFirebase() = info.isUsingFirebase || blockedByServer
    fun phoneNumber() = info.phoneNumber


    fun loadUserProfile() {
        loadAndSaveUserProfileUseCase.invoke(CoroutineScope(Dispatchers.IO))
    }

    override val loadingUiState: VerificationUiState
        get() = VerificationUiState(isLoading = true)

    override fun initialUiState(): VerificationUiState = VerificationUiState()
}
