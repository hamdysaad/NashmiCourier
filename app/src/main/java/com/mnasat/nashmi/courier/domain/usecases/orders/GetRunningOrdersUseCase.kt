package com.mnasat.nashmi.courier.domain.usecases.orders

import com.mnasat.nashmi.courier.data.repositories.orders.OrdersRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.CoroutineContext

@Singleton
class GetRunningOrdersUseCase @Inject constructor(private val repo: OrdersRepository) {


    suspend operator fun invoke(coroutineContext: CoroutineContext = Dispatchers.Default) =
        withContext(coroutineContext) {
            repo.getRunningOrders().map { it?.response?.filterNotNull() ?: emptyList() }
        }
}