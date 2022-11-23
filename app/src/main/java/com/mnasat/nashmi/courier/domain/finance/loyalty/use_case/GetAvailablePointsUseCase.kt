package com.mnasat.nashmi.courier.domain.finance.loyalty.use_case

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import base.shgardi.basestructure.data_layer.datasource.AbstractPagingSource
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.HistoryPointsTypes
import com.mnasat.nashmi.courier.domain.finance.loyalty.repository.LoyaltyRepository
import com.mnasat.nashmi.courier.presentation.finance.loyalty.points_history.ui_state.AvailablePointsItemUiState
import com.mnasat.nashmi.courier.presentation.finance.loyalty.points_history.ui_state.PointsEmptyUiState
import com.mnasat.nashmi.courier.presentation.finance.loyalty.points_history.ui_state.PointsHistoryListMainUiState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject


class GetAvailablePointsUseCase @Inject constructor(
    private val loyaltyRepository: LoyaltyRepository,
) {

    operator fun invoke(
        dispatcher: CoroutineDispatcher = Dispatchers.IO,
        lifecycleScope: CoroutineScope
    ): Flow<PagingData<PointsHistoryListMainUiState>> {
        return Pager(
            config = PagingConfig(pageSize = 10, enablePlaceholders = false),
            pagingSourceFactory = {
                object : AbstractPagingSource<PointsHistoryListMainUiState>() {

                    override val STARTING_PAGE_INDEX: Int
                        get() = 1

                    override suspend fun fetchData(
                        pageIndex: Int,
                        pageSize: Int
                    ): List<PointsHistoryListMainUiState> {
                        val result = loyaltyRepository.getAvailablePoints(pageIndex)
                        val items = mutableListOf<PointsHistoryListMainUiState>()
                        val data = result.data
                        if (data?.size == 0) nextPage = false

                        if (!nextPage && pageIndex == 1) {
                            items.add(PointsEmptyUiState(HistoryPointsTypes.EARNED))
                        } else {
                            data?.forEach { item ->
                                items.add(AvailablePointsItemUiState(item))
                            }
                        }
                        return items
                    }

                    override fun hasNextPages(): Boolean {
                        return nextPage
                    }
                }.getPagingSource()
            }
        ).flow.flowOn(dispatcher).cachedIn(lifecycleScope)
    }
}