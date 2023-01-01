package base.shgardi.basestructure.domain.usecaes.authentication.courierrelated.completeprofile

import base.shgardi.basestructure.base_di.IoDispatcher
import base.shgardi.basestructure.data.identity.datasources.courierrelated.completeprofile.CourierCompleteProfileStepsDataSource
import base.shgardi.basestructure.presentation.authentication.completeprofile.courier.step2.CourierProfileSecondStepRequest
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class SaveSecondStepRequestUseCase  @Inject constructor(
    private val dataSource: CourierCompleteProfileStepsDataSource,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) {

    suspend operator fun invoke(stepRequest: CourierProfileSecondStepRequest){
        withContext(dispatcher){
            dataSource.cacheSecondStep(stepRequest)
        }
    }
}