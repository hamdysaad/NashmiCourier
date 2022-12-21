package base.shgardi.basestructure.domain.usecaes.authentication.courierrelated.completeprofile

import base.shgardi.basestructure.base_di.IoDispatcher
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data.identity.datasources.courierrelated.completeprofile.CourierCompleteProfileStepsDataSource
import base.shgardi.basestructure.presentation.authentication.completeprofile.courier.step2.CourierProfileSecondStepRequest
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GetSecondStepRequestUseCase @Inject constructor(
    private val dataSource: CourierCompleteProfileStepsDataSource,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) {

    suspend operator fun invoke(): Resource<CourierProfileSecondStepRequest> {
        return withContext(dispatcher) {
            try {
                dataSource.getSecondStepFromCache()?.let {
                    return@withContext Resource.success(it)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                return@withContext Resource.error(e.localizedMessage, null)
            }
            return@withContext Resource.empty<CourierProfileSecondStepRequest>()
        }
    }
}