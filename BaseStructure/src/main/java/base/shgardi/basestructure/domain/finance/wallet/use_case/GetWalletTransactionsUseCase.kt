package base.shgardi.basestructure.domain.finance.wallet.use_case

import androidx.lifecycle.LifecycleCoroutineScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.cachedIn
import base.shgardi.basestructure.data_layer.datasource.AbstractPagingSource
import base.shgardi.basestructure.domain.finance.wallet.entity.transactionHistory.TransactionItem
import base.shgardi.basestructure.domain.finance.wallet.repository.WalletRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class GetWalletTransactionsUseCase @Inject constructor(
    private val repository: WalletRepository
) {

    fun invoke(
        dispatcher: CoroutineDispatcher = Dispatchers.Default,
        scope: LifecycleCoroutineScope
    ) =
        Pager(
            config = PagingConfig(pageSize = 10, enablePlaceholders = false),
            pagingSourceFactory = {
                object : AbstractPagingSource<TransactionItem>() {

                    override val STARTING_PAGE_INDEX: Int
                        get() = 1

                    override suspend fun fetchData(
                        PageIndex: Int,
                        PageSize: Int
                    ): List<TransactionItem> {
                        val result = repository.getTransactionHistory(PageIndex, PageSize)
                        var items = listOf<TransactionItem>()
                        val data = result.data
                        if (data?.size == 0) nextPage = false
                        else
                            items = data!!
                        return items
                    }

                    override fun hasNextPages(): Boolean {
                        return nextPage
                    }
                }.getPagingSource()
            }
        ).flow.flowOn(dispatcher).cachedIn(scope)

}
