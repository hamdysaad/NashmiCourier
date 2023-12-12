package shgardi.finance.wallet.domain.use_case

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import shgardi.finance.wallet.domain.ClaimMoneyRequestInterface
import shgardi.finance.wallet.domain.models.ClaimMoneyResult
import shgardi.finance.wallet.domain.models.UserClaimRequest
import shgardi.finance.wallet.domain.repository.WalletRepository
import javax.inject.Inject

class ClaimMoneyUseCase @Inject constructor(
    private val repository: WalletRepository,
    private val claimMoneyRequestInterface : ClaimMoneyRequestInterface
) {

   suspend fun invoke(
        request: UserClaimRequest,
        dispatcher: CoroutineDispatcher = Dispatchers.Default
    ) = withContext(dispatcher)  {
       val canWithdraw = claimMoneyRequestInterface.canWithdraw()
       if(!canWithdraw) return@withContext ClaimMoneyResult.CantWithdraw
       val claimResult = repository.claimMoney(request)
       if(claimResult.status.isSuccess())
           ClaimMoneyResult.Success
       else
           ClaimMoneyResult.Error(claimResult)
    }
}
