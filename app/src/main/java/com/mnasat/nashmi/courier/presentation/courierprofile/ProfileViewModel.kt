package com.mnasat.nashmi.courier.presentation.courierprofile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.base.authentication.completeProfile.User
import base.shgardi.basestructure.data_layer.DataLayerError
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.data_layer.remote.deferred.CallDeferedDataLayer
import base.shgardi.basestructure.image_url.imageIdentityURL
import com.mnasat.nashmi.courier.data.source.repositries.NewPersonalProfileRepo
import com.mnasat.nashmi.courier.domain.models.responses.*
import com.mnasat.nashmi.courier.domain.usecases.courierprofile.UpdateProfileDocuments
import com.mnasat.nashmi.courier.domain.usecases.ratesandreviews.GetUserRatingUseCase
import com.mnasat.nashmi.courier.presentation.base.BaseViewModel
import com.mnasat.nashmi.courier.presentation.utiles.EditDocumentEnum
import com.mnasat.nashmi.courier.presentation.utiles.EditDocumentStatuesEnum
import com.mnasat.nashmi.courier.presentation.utiles.getAppLanguage
import kotlinx.coroutines.Deferred
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import timber.log.Timber

class ProfileViewModel(
    var repo: NewPersonalProfileRepo,
    val updateProfileDocuments: UpdateProfileDocuments,
    val profilePref: ProfilePref,
    private val userRateUseCase: GetUserRatingUseCase
) : BaseViewModel() {

    fun getDriverCityArea(): LiveData<Resource<DriverAreaCityResponse?>> {
        return repo.getDriverAreaCity()
    }

    val updateDocumentsLiveData: MutableLiveData<Resource<UpdateDocumentResponse>> =
        MutableLiveData<Resource<UpdateDocumentResponse>>()
    val getDocumentsLiveData: MutableLiveData<Resource<List<Image>>> =
        MutableLiveData<Resource<List<Image>>>()
    val documentsChangeStatuesLiveData: MutableLiveData<Pair<Int, String>> =
        MutableLiveData<Pair<Int, String>>()

    val profileInfoLiveData: MutableLiveData<Resource<ProfileResponse>> = MutableLiveData()

    val profileDataLiveData: MutableLiveData<Resource<User>> = MutableLiveData()


    init {

        val user = profilePref.getUserInfo()

        profileDataLiveData.value = Resource.success(user)
    }


    fun getProfileDocuments() {
        getDocumentsLiveData.postValue(Resource.loading(null))
        object : CallDeferedDataLayer<UpdateDocumentResponse?>() {
            override fun fetchData(): Deferred<Response<UpdateDocumentResponse?>> {
                return updateProfileDocuments.getWaitingCourierDocuments()
            }

            override fun onError(messageError: DataLayerError) {
                getDocumentsLiveData.postValue(Resource.error(null))
            }

            override fun onFetchSuccess(response: UpdateDocumentResponse?) {
                if (response?.response?.images.isNullOrEmpty())
                    getDocumentsLiveData.postValue(Resource.success(null))
                else
                    getDocumentsLiveData.postValue(Resource.success(response?.response?.images))

                //// check if contain reject or approve
                checkEditDocumentsStatues(response, true)
            }

        }
    }

    private fun checkEditDocumentsStatues(
        response: UpdateDocumentResponse?,
        isFromGet: Boolean = false
    ) {

        saveApprovedImagesInLocal(response)

        Timber.d("courierConfirmUpdateDocumentDialog is ${profilePref.getUserInfo().courierConfirmUpdateDocumentDialog}")

        if (isFromGet) {
            if (profilePref.getUserInfo().courierConfirmUpdateDocumentDialog == true)
                return
            changeCourierConfirmUpdateDocumentDialog(true)
        }

        if (response?.response?.images?.any { it.status == EditDocumentStatuesEnum.Rejected.value } == true) {
            // in case of rejected extract reason
            response.response.images.last { it.status == EditDocumentStatuesEnum.Rejected.value }
                .apply {
                    documentsChangeStatuesLiveData.postValue(
                        Pair(
                            first = EditDocumentStatuesEnum.Rejected.value,
                            second = if (getAppLanguage() == "en-US")
                                rejectReason.en
                            else
                                rejectReason.ar
                        )
                    )
                }

        } else if (response?.response?.images?.all { it.status == EditDocumentStatuesEnum.Approved.value } == true)
            documentsChangeStatuesLiveData.postValue(
                Pair(
                    first = EditDocumentStatuesEnum.Approved.value,
                    second = ""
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
            .takeIf { !it.isNullOrEmpty() }
            ?.map {
                when (it.imageType) {
                    EditDocumentEnum.NatilonalityWithProfileImage.value ->
                        profilePref.setUserInfo(profilePref.getUserInfo().apply {
                            natilonalityWithProfileImage = imageIdentityURL + it.url
                        })
                    EditDocumentEnum.LicenceImage.value ->
                        profilePref.setUserInfo(profilePref.getUserInfo().apply {
                            licenseNumberPicture = imageIdentityURL + it.url
                        })
                    EditDocumentEnum.VehicleRegistrationImage.value ->
                        profilePref.setUserInfo(profilePref.getUserInfo().apply {
                            vehicleRegistrationImageURL = imageIdentityURL + it.url
                        })
                    EditDocumentEnum.NationalityImage.value ->
                        profilePref.setUserInfo(profilePref.getUserInfo().apply {
                            nationalIdImageUrl = imageIdentityURL + it.url
                        })
                }
            }
    }

    fun updateProfileDocuments(documents: List<EditDocumentItem>) {
        updateDocumentsLiveData.postValue(Resource.loading(null))
        val builder =
            MultipartBody.Builder().setType(MultipartBody.FORM)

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
                override fun fetchData(): Deferred<Response<UpdateDocumentResponse?>> {
                    return updateProfileDocuments.invoke(builder.build())
                }

                override fun onError(messageError: DataLayerError) {
                    Timber.d("updateDocumentError  $messageError.toString()")
                    updateDocumentsLiveData.postValue(Resource.error(null))
                }

                override fun onFetchSuccess(response: UpdateDocumentResponse?) {
                    changeCourierConfirmUpdateDocumentDialog(false)
                    Timber.d("courierConfirmUpdateDocumentDialog is ${profilePref.getUserInfo().courierConfirmUpdateDocumentDialog}")
                    Timber.d("updateDocumentSuccess  response.toString()")
                    updateDocumentsLiveData.postValue(Resource.success(null))
                    getDocumentsLiveData.postValue(Resource.success(response?.response?.images))
                    checkEditDocumentsStatues(response)
                }
            }

        } catch (e: Exception) {
        }
    }

    fun getUser() {

        object : CallDeferedDataLayer<GetProfileResponse?>() {
            override fun fetchData(): Deferred<Response<GetProfileResponse?>> {
                return updateProfileDocuments.getUserProfile()
            }

            override fun onError(messageError: DataLayerError) {
            }

            override fun onFetchSuccess(data: GetProfileResponse?) {
                Timber.d("profile is ${data?.response?.fullName}")
                saveUserInLocal(data?.response)
                profileInfoLiveData.postValue(
                    Resource(
                        status = Status.SUCCESS,
                        data = data?.response
                    )
                )
            }

            override fun onFetchErrorFromBody(errorBody: String?): String? {
                profileInfoLiveData.postValue(
                    Resource(
                        status = Status.ERROR,
                        message = getParsingErrorMessage(errorBody)
                    )
                )
                return super.onFetchErrorFromBody(errorBody)
            }
        }
    }

    private fun saveUserInLocal(profile: ProfileResponse?) {
        profile ?: return
        profilePref.setUserInfo(profilePref.getUserInfo().apply {
            name = profile.fullName
            email = profile.email
            id = profile.id
            gender = profile.gender
            profilePictureUrl = imageIdentityURL + profile.profilePictureUrl
            nationalId = profile.nationalId
            natilonalityWithProfileImage = imageIdentityURL + profile.photoWithIdImageURL
            licenseNumber = imageIdentityURL + profile.licenseNumber
            nationalIdImageUrl = imageIdentityURL + profile.nationalIdImageUrl
            id = profile.id
            licenseNumberPicture = imageIdentityURL + profile.licenseNumberPicture
            profilePicturePath = imageIdentityURL + profile.profilePictureUrl
            vehicleRegistrationImageURL = imageIdentityURL + profile.vehicleRegistrationImageURL
        })
    }


    suspend fun getUserRateUiState() = userRateUseCase.invoke()

}
