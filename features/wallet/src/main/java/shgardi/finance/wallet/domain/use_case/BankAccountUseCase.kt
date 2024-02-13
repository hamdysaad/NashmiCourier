package shgardi.finance.wallet.domain.use_case

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.cachedIn
import com.shgardi.basecore.data.AbstractPagingSource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOn
import shgardi.finance.wallet.BANK_ACCOUNTS
import shgardi.finance.wallet.domain.models.EmptyBankAccounts
import shgardi.finance.wallet.domain.repository.WalletRepository
import shgardi.finance.wallet.presentation.uistate.BankAccountsUiState
import shgardi.finance.wallet.presentation.withdraw.bankaccount.MainBankAccountUiState
import shgardi.finance.wallet.presentation.withdraw.bankaccount.SelectBankAccountUiState
import javax.inject.Inject

class BankAccountUseCase  @Inject constructor(val bankAccountRepository: WalletRepository) {

    fun getBankAccounts(
        dispatcher: CoroutineDispatcher = Dispatchers.Default,
        type: Int,
        viewModelScope: CoroutineScope
    ) =
        Pager(
            config = PagingConfig(pageSize = 10, enablePlaceholders = false),
            pagingSourceFactory = {
                object : AbstractPagingSource<MainBankAccountUiState>() {

                    override suspend fun fetchData(
                        PageIndex: Int,
                        PageSize: Int
                    ): List<MainBankAccountUiState> {
                        val result = bankAccountRepository.getBankAccount(PageIndex, PageSize)
                        val items = mutableListOf<MainBankAccountUiState>()
                        val data = result.data
                        nextPage = data?.size != 0
                        if (data?.size == 0 && PageIndex == 1) {
                            items.add(EmptyBankAccounts())
                        } else {
                            if (type == BANK_ACCOUNTS)
                                data?.forEach { item ->
                                    items.add(BankAccountsUiState(item))
                                }
                            else
                                data?.forEach { item ->
                                    items.add(SelectBankAccountUiState(item))
                                }
                        }
                        items.sortBy { it.state()?.isPrimary?.get() }
                        items.reverse()
                        return items
                    }

                    override fun hasNextPages(): Boolean {
                        return nextPage
                    }

                }.getPagingSource()
            }

        ).flow.flowOn(dispatcher).cachedIn(viewModelScope)

}