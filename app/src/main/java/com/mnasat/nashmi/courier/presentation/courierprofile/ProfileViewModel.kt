package com.mnasat.nashmi.courier.presentation.courierprofile

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.shgardilogger.presentation.network.NetworkStatus
import com.mnasat.nashmi.courier.domain.models.responses.EditDocumentItem
import com.mnasat.nashmi.courier.domain.models.responses.Image
import com.mnasat.nashmi.courier.domain.models.responses.UpdateDocumentResponse
import com.mnasat.nashmi.courier.domain.usecases.courierprofile.CourierVehicleInfoUseCas
import com.mnasat.nashmi.courier.domain.usecases.courierprofile.UpdateProfileDocuments
import com.mnasat.nashmi.courier.presentation.base.BaseViewModel
import com.mnasat.nashmi.courier.presentation.utiles.EditDocumentEnum
import com.mnasat.nashmi.courier.presentation.utiles.EditDocumentStatuesEnum
import com.mnasat.nashmi.courier.presentation.utiles.getAppLanguage
import com.shgardi.basecore.data.VehicleInfo
import com.shgardi.basecore.data.VehicleInfoSave
import com.shgardi.basecore.data.utils.images.imageIdentityURL
import com.shgardi.basecore.pref.ProfilePref
import com.shgardi.basecore.pref.User
import com.shgardi.network.AppBaseResponse
import com.shgardi.network.DataLayerError
import com.shgardi.network.NetworkResource
import com.shgardi.network.deferred.CallDeferedDataLayer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import retrofit2.Response
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    val updateProfileDocuments: UpdateProfileDocuments,
    val profilePref: ProfilePref,
    val vehicleInfoUseCase: CourierVehicleInfoUseCas
) : BaseViewModel() {

    val updateDocumentsLiveData: MutableLiveData<NetworkResource<UpdateDocumentResponse>> =
        MutableLiveData<NetworkResource<UpdateDocumentResponse>>()
    val getDocumentsLiveData: MutableLiveData<NetworkResource<List<Image>>> =
        MutableLiveData<NetworkResource<List<Image>>>()
    val documentsChangeStatuesLiveData: MutableLiveData<Pair<Int, String>> =
        MutableLiveData<Pair<Int, String>>()

    val profileDataLiveData: MutableLiveData<NetworkResource<User>> = MutableLiveData()

    private val _updateVehicleInfo = MutableStateFlow(VehicleInfoSave())
    val updateVehicleInfo = _updateVehicleInfo.asStateFlow()

    private val _vehiclePlateNumber = MutableStateFlow<String>("")
    val vehiclePlateNumber = _vehiclePlateNumber.asStateFlow()


    init {
        getUserPref()
    }

    fun getUserPref() {
        val user = profilePref.getUserInfo()
        profileDataLiveData.value = NetworkResource.success(user)
    }

    fun getProfileDocuments() {
        getDocumentsLiveData.postValue(NetworkResource.loading(null))
        object : CallDeferedDataLayer<UpdateDocumentResponse?>() {
            override suspend fun fetchData(): Deferred<Response<UpdateDocumentResponse?>> {
                return updateProfileDocuments.getWaitingCourierDocuments()
            }

            override fun onError(messageError: DataLayerError) {
                getDocumentsLiveData.postValue(NetworkResource.error(null))
            }

            override fun onFetchSuccess(response: UpdateDocumentResponse?) {
                if (response?.response?.images.isNullOrEmpty()) getDocumentsLiveData.postValue(
                    NetworkResource.success(null)
                )
                else getDocumentsLiveData.postValue(NetworkResource.success(response?.response?.images))

                //// check if contain reject or approve
                checkEditDocumentsStatues(response, true)
            }

        }
    }

    private fun checkEditDocumentsStatues(
        response: UpdateDocumentResponse?, isFromGet: Boolean = false
    ) {

        saveApprovedImagesInLocal(response)

        Timber.d("courierConfirmUpdateDocumentDialog is ${profilePref.getUserInfo().courierConfirmUpdateDocumentDialog}")

        if (isFromGet) {
            if (profilePref.getUserInfo().courierConfirmUpdateDocumentDialog == true) return
            changeCourierConfirmUpdateDocumentDialog(true)
        }

        if (response?.response?.images?.any { it.status == EditDocumentStatuesEnum.Rejected.value } == true) {
            // in case of rejected extract reason
            response.response.images.last { it.status == EditDocumentStatuesEnum.Rejected.value }
                .apply {
                    documentsChangeStatuesLiveData.postValue(
                        Pair(
                            first = EditDocumentStatuesEnum.Rejected.value,
                            second = if (getAppLanguage() == "en-US") rejectReason.en
                            else rejectReason.ar
                        )
                    )
                }

        } else if (response?.response?.images?.all { it.status == EditDocumentStatuesEnum.Approved.value } == true) documentsChangeStatuesLiveData.postValue(
            Pair(
                first = EditDocumentStatuesEnum.Approved.value, second = ""
            )
        )
    }

    private fun changeCourierConfirmUpdateDocumentDialog(flag: Boolean) {
        profilePref.setUserInfo(profilePref.getUserInfo().apply {
            this.courierConfirmUpdateDocumentDialog = flag
        })
    }

    private fun saveApprovedImagesInLocal(data: UpdateDocumentResponse?) {

        data?.response?.images?.filter { it.status == EditDocumentStatuesEnum.Approved.value }
            .takeIf { !it.isNullOrEmpty() }?.map {
                when (it.imageType) {
                    EditDocumentEnum.NatilonalityWithProfileImage.value -> profilePref.setUserInfo(
                        profilePref.getUserInfo().apply {
                            natilonalityWithProfileImage = imageIdentityURL + it.url
                        })
                    EditDocumentEnum.LicenceImage.value -> profilePref.setUserInfo(
                        profilePref.getUserInfo().apply {
                            licenseNumberPicture = imageIdentityURL + it.url
                        })
                    EditDocumentEnum.VehicleRegistrationImage.value -> profilePref.setUserInfo(
                        profilePref.getUserInfo().apply {
                            vehicleRegistrationImageURL = imageIdentityURL + it.url
                        })
                    EditDocumentEnum.NationalityImage.value -> profilePref.setUserInfo(
                        profilePref.getUserInfo().apply {
                            nationalIdImageUrl = imageIdentityURL + it.url
                        })
                }
            }
    }

    fun updateProfileDocuments(documents: List<EditDocumentItem>) {
        updateDocumentsLiveData.postValue(NetworkResource.loading(null))
        val builder = MultipartBody.Builder().setType(MultipartBody.FORM)

        try {
            val updatedList = documents.filter { it.newImageSelected != null }
            updatedList.map {
                if (it.newImageSelected != null) {
                    builder.addFormDataPart(
                        "model[${updatedList.indexOf(it)}].ImageType",
                        it.editDocumentType.toString() ?: ""
                    )
                    builder.addFormDataPart(
                        "model[${updatedList.indexOf(it)}].Image",
                        it.newImageSelected?.name,
                        RequestBody.create(MultipartBody.FORM, it.newImageSelected!!)
                    )
                }
            }

            object : CallDeferedDataLayer<UpdateDocumentResponse?>() {
                override suspend fun fetchData(): Deferred<Response<UpdateDocumentResponse?>> {
                    return updateProfileDocuments.invoke(builder.build())
                }

                override fun onError(messageError: DataLayerError) {
                    Timber.d("updateDocumentError  $messageError.toString()")
                    updateDocumentsLiveData.postValue(NetworkResource.error(null))
                }

                override fun onFetchSuccess(response: UpdateDocumentResponse?) {
                    changeCourierConfirmUpdateDocumentDialog(false)
                    Timber.d("courierConfirmUpdateDocumentDialog is ${profilePref.getUserInfo().courierConfirmUpdateDocumentDialog}")
                    Timber.d("updateDocumentSuccess  response.toString()")
                    updateDocumentsLiveData.postValue(NetworkResource.success(null))
                    getDocumentsLiveData.postValue(NetworkResource.success(response?.response?.images))
                    checkEditDocumentsStatues(response)
                }
            }

        } catch (e: Exception) {
        }
    }

    suspend fun getVehicleInfo(userId: String)= flow {
        emit(vehicleInfoUseCase.getCourierVehicleInfo(userId))
    }
    suspend fun updateCourierVehicleType(vehicleInfo: VehicleInfo) = flow {
        emit(vehicleInfoUseCase.updateCourierVehicleInfo(vehicleInfo))
    }

    suspend fun updateCourierVehicleType(vehicleInfo: VehicleInfoSave) = flow {
        val multipartBody = createMultipartBodyFromVehicleInfo(vehicleInfo)
        emit(vehicleInfoUseCase.updateCourierVehicleInfo(multipartBody))
    }
    private fun createMultipartBodyFromVehicleInfo(vehicleInfo: VehicleInfoSave): MultipartBody {

        val userId = profilePref.getUserInfo().id

        val builder = MultipartBody.Builder().setType(MultipartBody.FORM)
        builder.addFormDataPart("VehicleNumber", vehicleInfo.vehicleNumber ?: "")
            .addFormDataPart("VehicleTypeId", vehicleInfo.vehicleTypeId?.toInt().toString() ?: "")
            .addFormDataPart("UserId", userId ?: "")
            .addFormDataPart("IsHeavy", (vehicleInfo.isHeavy).toString())
        vehicleInfo.vehicleBackImgUpload?.let { backImgUpload ->
            builder.addFormDataPart(
                "VehicleBackImgUpload",
                backImgUpload.name,
                backImgUpload.asRequestBody(MultipartBody.FORM)
            )
        }
        vehicleInfo.vehicleFrontImgUpload?.let { frontImgUpload ->
            builder.addFormDataPart(
                "VehicleFrontImgUpload",
                frontImgUpload.name,
                frontImgUpload.asRequestBody(MultipartBody.FORM)
            )
        }

        return builder.build()
    }

    fun updateVehicleInfo(vehicleInfo: VehicleInfoSave?){
        _updateVehicleInfo.value= vehicleInfo?: VehicleInfoSave()
    }

    fun updateVehiclePlateNumber(string: String){
        _vehiclePlateNumber.value= string?: ""
    }
}
