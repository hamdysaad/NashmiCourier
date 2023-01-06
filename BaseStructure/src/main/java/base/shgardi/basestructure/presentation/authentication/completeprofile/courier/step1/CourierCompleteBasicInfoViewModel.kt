package base.shgardi.basestructure.presentation.authentication.completeprofile.courier.step1

import android.text.Editable
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.R
import base.shgardi.basestructure.data.identity.UserType
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.data.identity.models.responses.courierrelated.City
import base.shgardi.basestructure.data.identity.models.responses.courierrelated.Region
import base.shgardi.basestructure.domain.usecaes.authentication.courierrelated.GetRegionsListUseCase
import base.shgardi.basestructure.domain.usecaes.authentication.courierrelated.ValidateNationalIdUseCase
import base.shgardi.basestructure.presentation.BaseUiState
import base.shgardi.basestructure.presentation.BaseViewModel
import base.shgardi.basestructure.presentation.authentication.AuthenticationValidator
import dagger.hilt.android.lifecycle.HiltViewModel
import io.intercom.android.sdk.utilities.SimpleTextWatcher
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class CourierCompleteBasicInfoViewModel @Inject constructor(
    private val getRegionsUseCase: GetRegionsListUseCase,
    private val validationNationalIdUseCase: ValidateNationalIdUseCase
) : BaseViewModel<BaseUiState, CourierCompleteBasicInfoEvent>() {

    private val _request = MutableLiveData(CourierProfileFirstStepRequest())
    val request: LiveData<CourierProfileFirstStepRequest> = _request

    val nameWatcher = object : SimpleTextWatcher() {
        override fun afterTextChanged(s: Editable?) {
            s?.let {
                _request.value = _request.value?.copy(fullName = it.toString().trim())
            }
        }
    }

    val emailWatcher = object : SimpleTextWatcher() {
        override fun afterTextChanged(s: Editable?) {
            s?.let {
                _request.value = _request.value?.copy(email = it.toString().trim())
            }
        }
    }

    val nationalIdWatcher = object : SimpleTextWatcher() {
        override fun afterTextChanged(s: Editable?) {
            s?.let {
                _request.value = _request.value?.copy(nationalId = it.toString().trim())
            }
        }
    }

    fun setProfilePicture(profilePicture: File?) {
        _request.value = _request.value?.copy(profilePicture = profilePicture)
    }

    fun setSelectedGender(gender: String) {
        _request.value = _request.value?.copy(gender = gender)
    }

    fun getSelectedGender(): String? = _request.value?.gender

    fun getRegions(onSuccess: (List<Region>) -> Unit) {
        viewModelScope.launch {
            triggerLoadingState()
            val result = getRegionsUseCase.invoke()
            triggerUiState(BaseUiState())
            when (result.status) {
                Status.SUCCESS -> {
                    onSuccess(result.data ?: emptyList())
                }
                else -> {
                    triggerErrorState(result.message)
                }
            }
        }
    }

    fun setSelectedAreaAndCity(area: Region, city: City) {
        _request.value = _request.value?.copy(area = area, city = city)
    }

    override val loadingUiState: BaseUiState
        get() = BaseUiState(isLoading = true)

    override fun initialUiState(): BaseUiState {
        return BaseUiState()
    }

    override fun errorState(errorMessage: String?, errorResId: Int): BaseUiState {
        return BaseUiState(
            isError = true,
            errorMessage = errorMessage,
            errorResId = errorResId
        )
    }

    fun next() {
        viewModelScope.launch {
            if (validateRequest()) {
                val request = _request.value!!
                validationNationalIdUseCase.invoke(request.nationalId, UserType.DRIVER.typeId)
                    .collectLatest {
                        when (it.status) {
                            Status.LOADING -> triggerLoadingState()
                            Status.SUCCESS -> {
                                triggerUiState(initialUiState())
                                if (it.data?.isUsed == true) {
                                    triggerEvent(
                                        CourierCompleteBasicInfoEvent.ShowIdNotAvailible(
                                            it.data.phoneNumberEncrypted ?: ""
                                        )
                                    )
                                } else {
                                    triggerEvent(CourierCompleteBasicInfoEvent.GoToNextStep(request))
                                }
                            }
                            else -> {
                                triggerErrorState(it.message)
                            }
                        }
                    }
            }
        }
    }

    private fun validateRequest(): Boolean {
        val request = _request.value

        if (request == null) {
            triggerErrorState()
            return false
        }

        AuthenticationValidator.validateUserFullName(request.fullName).run {
            if (isNotValid()) {
                triggerErrorState(errorResId = errorResId ?: R.string.anErrorOccured)
                triggerEvent(CourierCompleteBasicInfoEvent.InvalidName)
                return false
            }
        }

        AuthenticationValidator.validateEmail(request.email).run {
            if (isNotValid()) {
                triggerErrorState(errorResId = errorResId ?: R.string.anErrorOccured)
                triggerEvent(CourierCompleteBasicInfoEvent.InvalidEmail)
                return false
            }
        }

        AuthenticationValidator.validateNationalId(request.nationalId).run {
            if (isNotValid()) {
                triggerErrorState(errorResId = errorResId ?: R.string.anErrorOccured)
                triggerEvent(CourierCompleteBasicInfoEvent.InvalidNationalID)
                return false
            }
        }

        if (request.area == null || request.city == null) {
            triggerErrorState(errorResId = R.string.please_select_area_region)
            return false
        }

        if (request.gender.isNullOrEmpty()) {
            triggerErrorState(errorResId = R.string.choose_your_gender)
            return false
        }

        if (request.profilePicture == null) {
            triggerErrorState(errorResId = R.string.please_select_profile_pic)
            return false
        }

        return true
    }

    fun setRequest(request: CourierProfileFirstStepRequest) {
        viewModelScope.launch {
            _request.value = request
        }
    }


}