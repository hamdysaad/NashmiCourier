package base.shgardi.basestructure.domain.usecaes.authentication.courierrelated.completeprofile

import base.shgardi.basestructure.base_di.IoDispatcher
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data.identity.datasources.courierrelated.completeprofile.CourierCompleteProfileStepsDataSource
import base.shgardi.basestructure.presentation.authentication.completeprofile.courier.step1.CourierProfileFirstStepRequest
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GetFirstStepRequestUseCase @Inject constructor(
    private val dataSource: CourierCompleteProfileStepsDataSource,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) {

    suspend operator fun invoke(): Resource<CourierProfileFirstStepRequest> {
        return withContext(dispatcher) {
            try {
                dataSource.getFirstStepFromCache()?.let {
                    return@withContext Resource.success(it)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                return@withContext Resource.error(e.localizedMessage, null)
            }
            return@withContext Resource.empty<CourierProfileFirstStepRequest>()
        }
    }
}