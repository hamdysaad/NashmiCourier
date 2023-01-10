package shgardi.finance.wallet.domain.use_case

import com.shgardi.network.NetworkResource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import shgardi.finance.wallet.domain.models.responses.CreateBankAccountRequest
import shgardi.finance.wallet.domain.repository.WalletRepository
import javax.inject.Inject

class CreateBankAccountUseCase  @Inject constructor(
    private val repository: WalletRepository
) {
    fun invoke(
        dispatcher: CoroutineDispatcher = Dispatchers.IO,
        request: CreateBankAccountRequest
    ) = flow {
        emit(NetworkResource.loading())
        val result = repository.createBankAccount(request)
        emit(result)
    }.flowOn(dispatcher)

}
