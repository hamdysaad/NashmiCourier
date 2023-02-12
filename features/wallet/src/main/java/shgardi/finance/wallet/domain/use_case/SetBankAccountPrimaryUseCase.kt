package shgardi.finance.wallet.domain.use_case

import com.shgardi.network.NetworkResource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import shgardi.finance.wallet.domain.models.SetBankAccAsPrimaryModel
import shgardi.finance.wallet.domain.repository.WalletRepository
import javax.inject.Inject

class SetBankAccountPrimaryUseCase  @Inject constructor(
    private val repository: WalletRepository
) {

    fun invoke(
        dispatcher: CoroutineDispatcher = Dispatchers.IO,
        request: SetBankAccAsPrimaryModel
    ) = flow {
        emit(NetworkResource.loading())
        val result = repository.setBankAccountAsPrimary(request)
        emit(result)
    }.flowOn(dispatcher)

}
