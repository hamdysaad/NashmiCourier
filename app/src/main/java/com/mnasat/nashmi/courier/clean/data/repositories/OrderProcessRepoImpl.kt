package com.mnasat.nashmi.courier.clean.data.repositories

import com.mnasat.nashmi.courier.clean.domain.repositories.OrderProcessRepo
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.domain.models.requests.CancelOrderModel
import com.mnasat.nashmi.courier.domain.models.requests.SetOrderIsReady
import com.mnasat.nashmi.courier.domain.models.responses.CancellationReasonResponse
import com.mnasat.nashmi.courier.domain.models.responses.OrderDetailsResponse
import com.mnasat.nashmi.courier.presentation.models.*
import com.mnasat.nashmi.courier.presentation.utiles.*
import com.shgardi.network.*
import com.shgardi.network.deferred.CallDeferedDataLayer
import com.shgardi.socket.SocketService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import retrofit2.Response
import shgardi.order.chat.group.utils.fromChatToNetworkResource
import timber.log.Timber

class OrderProcessRepoImpl(
    val apiServices: ApiServices,
    val socketService: SocketService
) : OrderProcessRepo {


}