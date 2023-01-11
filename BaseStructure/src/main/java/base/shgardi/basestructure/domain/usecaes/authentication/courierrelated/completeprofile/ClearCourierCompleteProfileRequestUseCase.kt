package base.shgardi.basestructure.domain.usecaes.authentication.courierrelated.completeprofile

import base.shgardi.basestructure.base_di.IoDispatcher
import base.shgardi.basestructure.data.identity.datasources.courierrelated.completeprofile.CourierCompleteProfileStepsDataSource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject

class ClearCourierCompleteProfileRequestUseCase @Inject constructor(
    private val dataSource: CourierCompleteProfileStepsDataSource,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) {

    suspend operator fun invoke() {
        CoroutineScope(dispatcher).launch {
            try {
                dataSource.clearCache()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}