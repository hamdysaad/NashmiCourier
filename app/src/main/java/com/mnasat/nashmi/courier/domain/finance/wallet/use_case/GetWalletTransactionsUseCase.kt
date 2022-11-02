package com.mnasat.nashmi.courier.domain.finance.wallet.use_case

import androidx.paging.Pager
import androidx.paging.PagingConfig
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import com.mnasat.nashmi.courier.domain.AbstractPagingSource
import com.mnasat.nashmi.courier.domain.finance.wallet.repository.WalletRepository
import com.mnasat.nashmi.courier.presentation.models.TransactionItem
import com.mnasat.nashmi.courier.presentation.models.TransactionMonthItem
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils.getMonthName
import com.mnasat.nashmi.courier.presentation.wallettransactions.ui_state.CourierItemTransactionHistory
import com.mnasat.nashmi.courier.presentation.wallettransactions.ui_state.ItemTransactionHistoryMonth
import com.mnasat.nashmi.courier.presentation.wallettransactions.ui_state.WalletTransactionsUiStateItem
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class GetWalletTransactionsUseCase  @Inject constructor(
    private val repository: WalletRepository
) {

    fun getRecentTransactions(dispatcher: CoroutineDispatcher = Dispatchers.Default) =
        flow {
            emit(Resource.loading(null))
            val result = repository.getTransactionHistory(1, 3)
            val items = mutableListOf<WalletTransactionsUiStateItem>()
            val data = result.data?.transactionsList
            data?.forEach { yearResponse ->
                yearResponse.monthData.forEach { monthData ->
                    monthData.dayData.forEach { dayData ->
                        items.add(
                            CourierItemTransactionHistory(
                                TransactionItem(
                                    amount = dayData.amount,
                                    createdAt = dayData.createdAt,
                                    description = dayData.description,
                                    transactionNumber = dayData.transactionNumber.ifEmpty { "" },
                                    transactionType = dayData.transactionType,
                                    transactionTypeId = dayData.transactionTypeId,
                                    paymentId = dayData.paymentId.toString(),
                                    orderId = dayData.orderId.toString(),
                                )
                            )
                        )
                    }
                }
            }

            emit(
                Resource(
                    status = Status.SUCCESS,
                    message = result.message,
                    data = items
                )
            )

        }.flowOn(dispatcher)

    private fun getTransactionItemHistory(data: List<WalletTransactionsUiStateItem>): List<WalletTransactionsUiStateItem> {
        val recentTransactions: MutableList<WalletTransactionsUiStateItem> = mutableListOf()
        loop@ for (i in data.indices) {
            if (data[i] is CourierItemTransactionHistory)
                recentTransactions.add(data[i])
            if (recentTransactions.size == 3) break@loop
        }
        return recentTransactions
    }

    fun invoke(dispatcher: CoroutineDispatcher = Dispatchers.Default) =
        Pager(
            config = PagingConfig(pageSize = 10, enablePlaceholders = false),
            pagingSourceFactory = {
                object : AbstractPagingSource<WalletTransactionsUiStateItem>() {

                    override val startPageIndex: Int
                        get() = 1

                    override suspend fun fetchData(
                        PageIndex: Int,
                        PageSize: Int
                    ): List<WalletTransactionsUiStateItem> {
                        val result = repository.getTransactionHistory(PageIndex, PageSize)
                        val items = mutableListOf<WalletTransactionsUiStateItem>()
                        val data = result.data?.transactionsList
                        if (data?.size == 0) nextPage = false
                        data?.forEach { yearResponse ->
                            yearResponse.monthData.forEach { monthData ->
                                items.add(
                                    ItemTransactionHistoryMonth(
                                        TransactionMonthItem(
                                            monthName = monthData.month.getMonthName(),
                                            yearName = yearResponse.year.toString()
                                        )
                                    )
                                )
                                monthData.dayData.forEach { dayData ->
                                    items.add(
                                        CourierItemTransactionHistory(
                                            TransactionItem(
                                                amount = dayData.amount,
                                                createdAt = dayData.createdAt,
                                                description = dayData.description,
                                                transactionNumber = dayData.transactionNumber.ifEmpty { "" },
                                                transactionType = dayData.transactionType,
                                                transactionTypeId = dayData.transactionTypeId,
                                                paymentId = dayData.paymentId.toString(),
                                                orderId = dayData.orderId.toString(),
                                            )
                                        )
                                    )
                                }
                            }
                        }
                        return items
                    }

                    override fun hasNextPages(): Boolean {
                        return nextPage
                    }
                }.getPagingSource()
            }
        ).flow.flowOn(dispatcher)


//            flow {
//                emit(Resource.loading(null))
//                val result = repository.getTransactionHistory(1, 100000)
//                val items = mutableListOf<WalletTransactionsUiStateItem>()
//                val data = result.data?.response
//                data?.forEach { yearResponse ->
//                    yearResponse.monthData.forEach { monthData ->
//                        items.add(ItemTransactionHistoryMonth(TransactionMonthItem(
//                                monthName = monthData.month.getMonthName(),
//                                yearName = yearResponse.year.toString()
//                        )))
//                        monthData.dayData.forEach { dayData ->
//                            items.add(ItemTransactionHistory(TransactionItem(
//                                    amount = dayData.amount,
//                                    createdAt = dayData.createdAt,
//                                    description = dayData.description,
//                                    transactionNumber = dayData.transactionNumber.ifEmpty { "" },
//                                    transactionType = dayData.transactionType,
//                                    transactionTypeId = dayData.transactionTypeId,
//                                    paymentId = dayData.paymentId.toString(),
//                                    orderId = dayData.orderId.toString(),
//                            )))
//                        }
//                    }
//                }
//                emit(
//                        Resource(
//                                status = Status.SUCCESS,
//                                message = result.message,
//                                data = items
//                        )
//                )
//            }.flowOn(dispatcher)
}
