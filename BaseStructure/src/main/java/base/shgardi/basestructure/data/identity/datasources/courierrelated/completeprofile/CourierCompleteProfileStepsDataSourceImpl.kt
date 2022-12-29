package base.shgardi.basestructure.data.identity.datasources.courierrelated.completeprofile

import android.content.Context
import base.shgardi.basestructure.base.BasePreferenceStorage
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.data.identity.models.responses.courierrelated.City
import base.shgardi.basestructure.data.identity.models.responses.courierrelated.Region
import base.shgardi.basestructure.presentation.authentication.completeprofile.courier.step1.CourierProfileFirstStepRequest
import base.shgardi.basestructure.presentation.authentication.completeprofile.courier.step2.CourierProfileSecondStepRequest
import base.shgardi.basestructure.presentation.authentication.completeprofile.courier.step3.CourierProfileThirdStepRequest
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.io.File

class CourierCompleteProfileStepsDataSourceImpl(
    context: Context,
    private val profilePref: ProfilePref,
    private val dispatcher: CoroutineDispatcher
) : BasePreferenceStorage(context), CourierCompleteProfileStepsDataSource {

    companion object {
        private const val NAME_TAG = "STEP_1_Name"
        private const val EMAIL_TAG = "STEP_1_Email"
        private const val NATIONAL_ID_TAG = "STEP_1_National_ID"
        private const val PROFILE_PIC_TAG = "STEP_1_Profile_Pic"
        private const val GENDER_TAG = "STEP_1_Gender"
        private const val AREA_TAG = "STEP_1_Area"
        private const val CITY_TAG = "STEP_1_City"

        private const val DRIVING_LICENCE_TAG = "STEP_2_Driving_licence"
        private const val DRIVING_REGISTRATION_TAG = "STEP_2_Driving_Registration"

        private const val ID_PIC_TAG = "STEP_3_ID"
        private const val PHOTO_WITH_ID_TAG = "STEP_3_Photo_With_ID"


        private fun nameTag(id: String) = "$NAME_TAG#$id"
        private fun emailTag(id: String) = "$EMAIL_TAG#$id"
        private fun nationalId(id: String) = "$NATIONAL_ID_TAG#$id"
        private fun profilePicTag(id: String) = "$PROFILE_PIC_TAG#$id"
        private fun genderTag(id: String) = "$GENDER_TAG#$id"
        private fun areaTag(id: String) = "$AREA_TAG#$id"
        private fun cityTag(id: String) = "$CITY_TAG#$id"

        private fun drivingLicenceTag(id: String) = "$DRIVING_LICENCE_TAG#$id"
        private fun vehicleRegistrationTag(id: String) = "$DRIVING_REGISTRATION_TAG#$id"

        private fun idPicTag(id: String) = "$ID_PIC_TAG#$id"
        private fun photoWithIdTag(id: String) = "$PHOTO_WITH_ID_TAG#$id"
    }

    override suspend fun cacheFirstStep(stepRequest: CourierProfileFirstStepRequest) {
        withContext(dispatcher) {
            profilePref.getUserInfo().id?.let {
                putString(nameTag(it), stepRequest.fullName)
                putString(emailTag(it), stepRequest.email)
                putString(nationalId(it), stepRequest.nationalId)
                putString(profilePicTag(it), stepRequest.profilePicture?.path)
                putString(genderTag(it), stepRequest.gender)
                putString(areaTag(it), Gson().toJson(stepRequest.area))
                putString(cityTag(it), Gson().toJson(stepRequest.city))
            }
        }
    }

    override suspend fun getFirstStepFromCache(): CourierProfileFirstStepRequest? {
        return withContext(dispatcher) {
            profilePref.getUserInfo().id?.let { id ->
                return@withContext CourierProfileFirstStepRequest(
                    fullName = getString(nameTag(id), "") ?: "",
                    email = getString(emailTag(id), "") ?: "",
                    nationalId = getString(nationalId(id), "") ?: "",
                    profilePicture = getString(profilePicTag(id), null)?.let { File(it) },
                    gender = getString(genderTag(id), "") ?: "",
                    area = getString(areaTag(id), null)?.let {
                        Gson().fromJson(
                            it,
                            Region::class.java
                        )
                    },
                    city = getString(cityTag(id), null)?.let {
                        Gson().fromJson(it, City::class.java)
                    }
                )
            }
            null
        }
    }

    override suspend fun cacheSecondStep(stepRequest: CourierProfileSecondStepRequest) {
        withContext(dispatcher) {
            profilePref.getUserInfo().id?.let {
                putString(drivingLicenceTag(it), stepRequest.drivingLicenceFile?.path)
                putString(vehicleRegistrationTag(it), stepRequest.vehicleRegistrationFile?.path)
            }
        }
    }

    override suspend fun getSecondStepFromCache(): CourierProfileSecondStepRequest? {
        return withContext(dispatcher) {
            profilePref.getUserInfo().id?.let { id ->
                return@withContext CourierProfileSecondStepRequest(
                    drivingLicenceFile = getString(drivingLicenceTag(id), null)?.let { File(it) },
                    vehicleRegistrationFile = getString(vehicleRegistrationTag(id), null)?.let {
                        File(
                            it
                        )
                    },
                )
            }
            null
        }
    }

    override suspend fun cacheThirdStep(stepRequest: CourierProfileThirdStepRequest) {
        withContext(dispatcher) {
            profilePref.getUserInfo().id?.let {
                putString(idPicTag(it), stepRequest.idFile?.path)
                putString(photoWithIdTag(it), stepRequest.photoWithIdFile?.path)
            }
        }
    }

    override suspend fun getThirdStepFromCache(): CourierProfileThirdStepRequest? {
        return withContext(dispatcher) {
            profilePref.getUserInfo().id?.let { id ->
                return@withContext CourierProfileThirdStepRequest(
                    idFile = getString(idPicTag(id), null)?.let { File(it) },
                    photoWithIdFile = getString(photoWithIdTag(id), null)?.let {
                        File(
                            it
                        )
                    }
                )
            }
            null
        }
    }

    override suspend fun clearCache() {
        withContext(dispatcher) {
            val id = profilePref.getUserInfo().id
            id?.let {

                getString(profilePicTag(id), null)?.let { File(it) }?.delete()
                getString(drivingLicenceTag(id), null)?.let { File(it) }?.delete()
                getString(vehicleRegistrationTag(id), null)?.let { File(it) }?.delete()
                getString(idPicTag(id), null)?.let { File(it) }?.delete()
                getString(photoWithIdTag(id), null)?.let { File(it) }?.delete()

                remove(nameTag(id))
                remove(emailTag(id))
                remove(nationalId(id))
                remove(profilePicTag(id))
                remove(genderTag(id))
                remove(areaTag(id))
                remove(cityTag(id))
                remove(drivingLicenceTag(id))
                remove(vehicleRegistrationTag(id))
                remove(idPicTag(id))
                remove(photoWithIdTag(id))

            }
        }
    }

}