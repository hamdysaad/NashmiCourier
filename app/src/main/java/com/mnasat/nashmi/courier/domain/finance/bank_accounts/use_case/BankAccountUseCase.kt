package com.mnasat.nashmi.courier.domain.finance.bank_accounts.use_case

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.cachedIn
import com.mnasat.nashmi.courier.domain.AbstractPagingSource
import com.mnasat.nashmi.courier.domain.finance.bank_accounts.repository.BankAccountRepository
import com.mnasat.nashmi.courier.presentation.finance.bankaccountlist.uiState.BankAccountsUiState
import com.mnasat.nashmi.courier.presentation.finance.bankaccountlist.uiState.EmptyBankAccounts
import com.mnasat.nashmi.courier.presentation.finance.bankaccountlist.uiState.MainBankAccountUiState
import com.mnasat.nashmi.courier.presentation.finance.bankaccountlist.uiState.SelectBankAccountUiState
import com.mnasat.nashmi.courier.presentation.utiles.BANK_ACCOUNTS
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class BankAccountUseCase  @Inject constructor(val bankAccountRepository: BankAccountRepository) {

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
                        items.sortBy { it.state()?.isPrimary }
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