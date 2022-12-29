package base.shgardi.basestructure.data.identity.datasources.courierrelated.completeprofile

import base.shgardi.basestructure.presentation.authentication.completeprofile.courier.step1.CourierProfileFirstStepRequest
import base.shgardi.basestructure.presentation.authentication.completeprofile.courier.step2.CourierProfileSecondStepRequest
import base.shgardi.basestructure.presentation.authentication.completeprofile.courier.step3.CourierProfileThirdStepRequest

interface CourierCompleteProfileStepsDataSource {


    suspend fun cacheFirstStep(stepRequest: CourierProfileFirstStepRequest)
    suspend fun getFirstStepFromCache(): CourierProfileFirstStepRequest?

    suspend fun cacheSecondStep(stepRequest: CourierProfileSecondStepRequest)
    suspend fun getSecondStepFromCache(): CourierProfileSecondStepRequest?

    suspend fun cacheThirdStep(stepRequest: CourierProfileThirdStepRequest)
    suspend fun getThirdStepFromCache(): CourierProfileThirdStepRequest?

    suspend fun clearCache()
}