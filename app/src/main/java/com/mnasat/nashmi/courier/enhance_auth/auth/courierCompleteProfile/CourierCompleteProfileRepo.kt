package com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile

import androidx.lifecycle.LiveData
import base.shgardi.basestructure.App_base.auth.Auth
import base.shgardi.basestructure.App_base.data.BaseApiService
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.base.authentication.completeProfile.base.CompleteProfileRepo
import base.shgardi.basestructure.base.authentication.completeProfile.model.CompleteProfileRequest
import base.shgardi.basestructure.base.authentication.completeProfile.model.CompleteProfileResponse
import base.shgardi.basestructure.data_layer.ApiResponse
import base.shgardi.basestructure.data_layer.ContextProviders
import base.shgardi.basestructure.data_layer.NetworkBoundResource
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.dialogs.FinalRegionsResponse
import com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.dialogs.model.nationIdResponse.NationalIdResponse
import com.mnasat.nashmi.courier.revamp.base_integration.data.ApiService
import com.mnasat.nashmi.courier.ui.fragment.personalprofile.model.DriverAreaCityResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody


class CourierCompleteProfileRepo(
        val apiService: ApiService,
        BaseApiService: BaseApiService,
        contextProviders: ContextProviders,
        auth: Auth,
        profilePref: ProfilePref
) : CompleteProfileRepo(BaseApiService, contextProviders, auth, profilePref) {

    override fun completeProfile(user: Any?): LiveData<Resource<CompleteProfileResponse?>> {
        return object : NetworkBoundResource<CompleteProfileResponse?, CompleteProfileResponse?>(
                contextProviders
        ) {
            override fun createCall(): LiveData<ApiResponse<CompleteProfileResponse?>> {
                val request = user as? CompleteProfileRequest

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
                                    RequestBody.create(MultipartBody.FORM, request?.licenceImage)
                            )
                            .addFormDataPart(
                                    "natilonalityWithProfileImage",
                                    request?.natilonalityWithProfileImage?.name,
                                    RequestBody.create(
                                            MultipartBody.FORM,
                                            request?.natilonalityWithProfileImage
                                    )
                            )
                            .addFormDataPart(
                                    "nationalityImage",
                                    request?.nationalityImage?.name,
                                    RequestBody.create(MultipartBody.FORM, request?.nationalityImage)
                            )
                            .addFormDataPart(
                                    "profileImage",
                                    request?.profileImage?.name,
                                    RequestBody.create(MultipartBody.FORM, request?.profileImage)
                            )
                } catch (e: Exception) {

                }


                /*val hashMap = hashMapOf<String, RequestBody?>()

                hashMap.put("fullName", stringToRequestBody(request.fullName))
                hashMap.put("email", stringToRequestBody(request.email))
                hashMap.put("nationalId", stringToRequestBody(request.nationalId))
                hashMap.put("areaId", stringToRequestBody(request.areaId?.toString()))
                hashMap.put("cityId", stringToRequestBody(request.cityId?.toString()))
                hashMap.put(
                    "natilonalityWithProfileImage",
                    mRequestBody(request.natilonalityWithProfileImage)
                )
                hashMap.put("licenceImage", mRequestBody(request.licenceImage))
                hashMap.put("nationalityImage", mRequestBody(request.nationalityImage))
                hashMap.put("profileImage", mRequestBody(request.profileImage))*/

                return apiService.completeProfileDriver(builder.build())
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
                    email = (user as CompleteProfileRequest).email
                    name = user.fullName?.trim()
                    //profilePicturePath = user.profileImage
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