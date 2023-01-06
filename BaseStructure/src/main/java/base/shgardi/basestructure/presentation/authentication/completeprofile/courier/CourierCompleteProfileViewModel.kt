package base.shgardi.basestructure.presentation.authentication.completeprofile.courier

import androidx.annotation.IntRange
import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.data.identity.models.requests.CourierCompleteProfileRequest
import base.shgardi.basestructure.domain.usecaes.authentication.courierrelated.completeprofile.*
import base.shgardi.basestructure.presentation.BaseViewModel
import base.shgardi.basestructure.presentation.authentication.completeprofile.courier.step1.CourierProfileFirstStepRequest
import base.shgardi.basestructure.presentation.authentication.completeprofile.courier.step2.CourierProfileSecondStepRequest
import base.shgardi.basestructure.presentation.authentication.completeprofile.courier.step3.CourierProfileThirdStepRequest
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CourierCompleteProfileViewModel @Inject constructor(
    private val getFirstStepRequestUseCase: GetFirstStepRequestUseCase,
    private val getSecondStepRequestUseCase: GetSecondStepRequestUseCase,
    private val getThirdStepRequestUseCase: GetThirdStepRequestUseCase,
    private val saveFirstStepRequestUseCase: SaveFirstStepRequestUseCase,
    private val saveSecondStepRequestUseCase: SaveSecondStepRequestUseCase,
    private val saveThirdStepRequestUseCase: SaveThirdStepRequestUseCase,
    private val completeProfileUseCase: CourierCompleteProfileUseCase
) : BaseViewModel<CourierCompleteProfileUiState, CourierCompleteProfileEvents>() {

    //Indicator saying that we are using this viewModel in creating or update
    private var isUpdate = false
    private var currentStep = 0

    private var firstStepRequest: CourierProfileFirstStepRequest? = null
    private var secondStepRequest: CourierProfileSecondStepRequest? = null
    private var thirdStepRequest: CourierProfileThirdStepRequest? = null

    override val loadingUiState: CourierCompleteProfileUiState
        get() = CourierCompleteProfileUiState(isLoading = true)

    override fun initialUiState(): CourierCompleteProfileUiState {
        return CourierCompleteProfileUiState()
    }

    override fun errorState(errorMessage: String?, errorResId: Int): CourierCompleteProfileUiState {
        return CourierCompleteProfileUiState(
            isError = true,
            errorMessage = errorMessage,
            errorResId = errorResId
        )
    }

    fun setStep(@IntRange(from = 0, to = 3) step: Int) {
        currentStep = step
        triggerEvent(CourierCompleteProfileEvents.SetStep(step))
    }

    fun setFirstStepRequest(request: CourierProfileFirstStepRequest) {
        viewModelScope.launch {
            firstStepRequest = request
            saveFirstStepRequestUseCase.invoke(request)
        }
    }

    fun getFirstStepIfCached(onExists: (CourierProfileFirstStepRequest) -> Unit) {
        viewModelScope.launch {
            val result = getFirstStepRequestUseCase.invoke()
            if (result.status == Status.SUCCESS)
                onExists(result.data!!)
        }
    }

    fun setSecondStepRequest(request: CourierProfileSecondStepRequest) {
        viewModelScope.launch {
            secondStepRequest = request
            saveSecondStepRequestUseCase.invoke(request)
        }
    }

    fun getSecondStepIfCached(onExists: (CourierProfileSecondStepRequest) -> Unit) {
        viewModelScope.launch {
            val result = getSecondStepRequestUseCase.invoke()
            if (result.status == Status.SUCCESS)
                onExists(result.data!!)
        }
    }

    fun setThirdStepRequest(request: CourierProfileThirdStepRequest) {
        viewModelScope.launch {
            thirdStepRequest = request
            saveThirdStepRequestUseCase.invoke(request)
        }
    }

    fun getThirdStepIfCached(onExists: (CourierProfileThirdStepRequest) -> Unit) {
        viewModelScope.launch {
            val result = getThirdStepRequestUseCase.invoke()
            if (result.status == Status.SUCCESS)
                onExists(result.data!!)
        }
    }

    fun completeProfile() {
        viewModelScope.launch(exceptionHandler) {
            val request = CourierCompleteProfileRequest().apply {
                firstStepRequest?.let {
                    fullName = it.fullName
                    email = it.email
                    gender = it.gender
                    profileImage = it.profilePicture
                    areaId = it.area?.id
                    cityId = it.city?.id
                    nationalId = it.nationalId
                }

                secondStepRequest?.let {
                    vehicleRegistrationImage = it.vehicleRegistrationFile
                    drivingLicenceImage = it.drivingLicenceFile
                }

                thirdStepRequest?.let {
                    photoWithNationalIdImage = it.photoWithIdFile
                    nationalityIdImage = it.idFile
                }
            }

            completeProfileUseCase.invoke(request).collectLatest {
                when (it.status) {
                    Status.LOADING -> triggerLoadingState()
                    Status.SUCCESS -> {
                        triggerUiState(CourierCompleteProfileUiState(isProfileCompletedSuccessfully = true))
                        if (!isUpdate)
                            triggerEvent(CourierCompleteProfileEvents.ShowWaitingForReviewDialog)
                        else {
                            triggerEvent(CourierCompleteProfileEvents.GoToMain)
                        }
                    }
                    else -> triggerErrorState(it.message)
                }
            }

        }
    }

    fun setIsUpdate(isUpdate: Boolean) {
        this.isUpdate = isUpdate
    }


}