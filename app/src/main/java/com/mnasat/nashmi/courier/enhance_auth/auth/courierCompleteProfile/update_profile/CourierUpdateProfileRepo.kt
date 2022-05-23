package com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.update_profile

import androidx.lifecycle.LiveData
import base.shgardi.basestructure.App
import base.shgardi.basestructure.app_base.auth.Auth
import base.shgardi.basestructure.app_base.data.BaseApiService
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.base.authentication.completeProfile.model.CompleteProfileResponse
import base.shgardi.basestructure.data_layer.ApiResponse
import base.shgardi.basestructure.data_layer.ContextProviders
import base.shgardi.basestructure.data_layer.NetworkBoundResource
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.data.repositories.repositries.CourierCompleteProfileRepo
import com.mnasat.nashmi.courier.domain.models.requests.CourierCompleteProfileRequest
import okhttp3.MultipartBody
import okhttp3.RequestBody

class CourierUpdateProfileRepo(
    apiService: ApiServices,
    BaseApiService: BaseApiService,
    contextProviders: ContextProviders,
    auth: Auth,
    profilePref: ProfilePref,
    app: App
) : CourierCompleteProfileRepo(
    apiService,
    BaseApiService,
    contextProviders,
    auth,
    profilePref,
    app
) {


    fun updateProfile(user: Any?): LiveData<Resource<CompleteProfileResponse?>> {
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
                            "profileImage",
                            request?.profileImage?.name,
                            RequestBody.create(MultipartBody.FORM, request?.profileImage!!)
                        )
                        .addFormDataPart(
                            "VehicleRegistration",
                            request?.VehicleRegistration?.name,
                            RequestBody.create(MultipartBody.FORM, request?.VehicleRegistration!!)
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
                    isComplete = true
                }
                profilePref.setUserInfo(mUser)
                itemsData = item
            }

        }.asLiveData()

    }
}