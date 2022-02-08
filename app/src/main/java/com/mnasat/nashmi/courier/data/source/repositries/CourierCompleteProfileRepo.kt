package com.mnasat.nashmi.courier.data.source.repositries

import androidx.lifecycle.LiveData
import base.shgardi.basestructure.App
import base.shgardi.basestructure.App_base.auth.Auth
import base.shgardi.basestructure.App_base.data.BaseApiService
import base.shgardi.basestructure.base.authentication.AuthRepo
import base.shgardi.basestructure.base.authentication.ProfilePref
import com.mnasat.nashmi.courier.domain.models.responses.NationalIdResponse
import base.shgardi.basestructure.base.authentication.completeProfile.model.CompleteProfileResponse
import base.shgardi.basestructure.data_layer.ApiResponse
import base.shgardi.basestructure.data_layer.ContextProviders
import base.shgardi.basestructure.data_layer.NetworkBoundResource
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.image_url.imageIdentityURL
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.domain.models.requests.CourierCompleteProfileRequest
import com.mnasat.nashmi.courier.domain.models.responses.FinalRegionsResponse
import com.mnasat.nashmi.courier.domain.models.responses.DriverAreaCityResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody


open class CourierCompleteProfileRepo(
    val apiService: ApiServices,
    BaseApiService: BaseApiService,
    contextProviders: ContextProviders,
    auth: Auth,
    profilePref: ProfilePref,
    app:App) : AuthRepo(auth ,BaseApiService , profilePref , contextProviders , app) {

   override fun completeProfile(user: Any?): LiveData<Resource<CompleteProfileResponse?>> {
        return object : NetworkBoundResource<CompleteProfileResponse?, CompleteProfileResponse?>(
            contextProviders
        ) {
            override fun createCall(): LiveData<ApiResponse<CompleteProfileResponse?>> {
                val request = user as? CourierCompleteProfileRequest

                val builder =
                    MultipartBody.Builder().setType(MultipartBody.FORM)

                try {
                    builder.addFormDataPart("fullName", request?.fullName ?: "")
                        .addFormDataPart("email", request?.email ?: "")
                        .addFormDataPart("nationalId", request?.nationalId ?: "")
                        .addFormDataPart("email", request?.email ?: "")
                        .addFormDataPart("gender", request?.gender ?: "")
                        .addFormDataPart("areaId", request?.areaId?.toString() ?: "")
                        .addFormDataPart("cityId", request?.cityId?.toString() ?: "")
                        .addFormDataPart(
                            "licenceImage",
                            request?.licenceImage?.name,
                            RequestBody.create(MultipartBody.FORM, request?.licenceImage!!)
                        )
                        .addFormDataPart(
                            "natilonalityWithProfileImage",
                            request?.natilonalityWithProfileImage?.name,
                            RequestBody.create(
                                MultipartBody.FORM,
                                request?.natilonalityWithProfileImage!!
                            )
                        )
                        .addFormDataPart(
                            "nationalityImage",
                            request?.nationalityImage?.name,
                            RequestBody.create(MultipartBody.FORM, request?.nationalityImage!!)
                        )
                        .addFormDataPart(
                            "VehicleRegistration",
                            request?.VehicleRegistration?.name,
                            RequestBody.create(MultipartBody.FORM, request?.VehicleRegistration!!)
                        )
                        .addFormDataPart(
                            "profileImage",
                            request?.profileImage?.name,
                            RequestBody.create(MultipartBody.FORM, request?.profileImage!!)
                        )
                } catch (e: Exception) {

                }

                return baseApiService.completeProfileDriver(builder.build())
            }

            override fun getResult(): CompleteProfileResponse? {
                return itemsData
            }

            override fun saveCallResult(item: CompleteProfileResponse?) {
                auth.saveAuthData(auth.getAuthData()?.apply {
                    accessToken = item?.response?.accessToken
                    refreshToken = item?.response?.refreshToken
                })

                val mUser = profilePref.getUserInfo().apply {
                    email = (user as CourierCompleteProfileRequest).email
                    name = user.fullName?.trim()
                    //profilePicturePath = user.profileImage
                    profilePictureUrl = imageIdentityURL +  user.profileImage
                    nationalId = user.nationalId
                    gender = user.gender
                    licenseNumberPicture = imageIdentityURL + user.licenceImage
                    nationalIdImageUrl = imageIdentityURL + user.nationalityImage
                    natilonalityWithProfileImage = imageIdentityURL + user.natilonalityWithProfileImage
                    vehicleRegistrationImageURL = imageIdentityURL + user.VehicleRegistration
                    isComplete = true
                }
                profilePref.setUserInfo(mUser)
                itemsData = item
            }

        }.asLiveData()
    }

    fun getRegions(): LiveData<Resource<FinalRegionsResponse>> {
        return object :
            NetworkBoundResource<FinalRegionsResponse, FinalRegionsResponse?>(contextProviders) {
            override fun saveCallResult(item: FinalRegionsResponse?) {
                itemsData = item
            }

            override fun getResult(): FinalRegionsResponse? = itemsData

            override fun createCall(): LiveData<ApiResponse<FinalRegionsResponse?>> {
                return apiService.getFinalRegions()
            }

        }.asLiveData()
    }
    fun validateNationalId(nationalId: String?): LiveData<Resource<NationalIdResponse>> {
        return object :
            NetworkBoundResource<NationalIdResponse, NationalIdResponse?>(contextProviders) {
            override fun saveCallResult(item: NationalIdResponse?) {
                itemsData = item
            }

            override fun getResult(): NationalIdResponse? = itemsData

            override fun createCall(): LiveData<ApiResponse<NationalIdResponse?>> {
                return apiService.validateNationalID(nationalId)
            }

        }.asLiveData()
    }
    fun getDriverAreaCity(): LiveData<Resource<DriverAreaCityResponse?>> {
        return object : NetworkBoundResource<DriverAreaCityResponse?, DriverAreaCityResponse?>(contextProviders) {
            override fun createCall(): LiveData<ApiResponse<DriverAreaCityResponse?>> {
                return apiService.getDriverAreaCity()
            }

            override fun getResult(): DriverAreaCityResponse? {
                return itemsData
            }

            override fun saveCallResult(item: DriverAreaCityResponse?) {
                itemsData = item
            }

        }.asLiveData()


    }
}