package com.mnasat.nashmi.courier.domain.usecases.orders.historyOrder

import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.wrappers.resourceswrapper.ResourcesWrapper
import base.shgardi.basestructure.image_url.imageIdentityURL
import base.shgardi.basestructure.image_url.imageOrderingURL
import base.shgardi.basestructure.presentation.rate.OrderType
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.datasource.remote.orders.order_history_details.HistoryOrderDetails
import com.mnasat.nashmi.courier.data.repositories.orders.OrdersRepository
import com.mnasat.nashmi.courier.presentation.invoiceorder.historyorderdetails.*
import com.mnasat.nashmi.courier.presentation.models.ItemDetailsModel
import com.mnasat.nashmi.courier.presentation.models.PaymentType
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils.DATE_WITH_DASHES_FORMAT
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils.TIME_24_FORMAT
import com.mnasat.nashmi.courier.presentation.utiles.OrderStateEnum
import com.mnasat.nashmi.courier.presentation.utiles.handleImageUrl
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import java.lang.reflect.Type
import kotlin.math.roundToInt


class GetHistoryOrderDetailsUseCase(
    private val ordersRepository: OrdersRepository,
    private val wrapper: ResourcesWrapper,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) {

    suspend operator fun invoke(orderId: String) = flow {
        val orderDetails = ordersRepository.getHistoryOrderDetails(orderId)
        val uiStae =  orderDetails.map { data ->
            data?.order?.let { order ->
                with(order) {
                    OrderUiState(
                        orderId = id,
                        orderNumber = orderNumber,
                        orderType = base.shgardi.basestructure.presentation.rate.OrderType.Type.fromType(
                            orderType
                        ) ?: base.shgardi.basestructure.presentation.rate.OrderType.Type.FOOD,
                        status = (com.mnasat.nashmi.courier.presentation.utiles.OrderStateEnum.fromStatus(
                            orderStatus
                        )
                            ?: com.mnasat.nashmi.courier.presentation.utiles.OrderStateEnum.SUBMITTED).resId,
                        payment = mapPaymentType(paymentType),
                        date = com.mnasat.nashmi.courier.presentation.utiles.DateUtils.convertServerDateWithFormat(
                            date,
                            com.mnasat.nashmi.courier.presentation.utiles.DateUtils.simpleDateFormat(com.mnasat.nashmi.courier.presentation.utiles.DateUtils.DATE_WITH_DASHES_FORMAT)
                        ),
                        time = com.mnasat.nashmi.courier.presentation.utiles.DateUtils.convertServerDateWithFormat(
                            date,
                            com.mnasat.nashmi.courier.presentation.utiles.DateUtils.simpleDateFormat(com.mnasat.nashmi.courier.presentation.utiles.DateUtils.TIME_12_FORMAT)
                        ),
                        address = mapAddress(data),
                        invoice = InvoiceUiState(
                            invoiceImage = invoiceImageURL?.let { url ->
                                base.shgardi.basestructure.image_url.imageOrderingURL.plus(
                                    url
                                )
                            },
                            totalInvoice = finalTotal.roundToInt(),
                            orderPrice = price.roundToInt(),
                            deliveryFees = deliveryFee.roundToInt(),
                            tips = extraFee.roundToInt()
                        ),
                        user = with(data.user) {
                            UserUiState(
                                id = id,
                                name = fullName,
                                image = profilePictureURL?.let { url ->
                                    base.shgardi.basestructure.image_url.imageIdentityURL.plus(
                                        url
                                    )
                                },
                                imageName = profilePictureURL,
                                rate = data.orderRate?.orderUserRate?.toFloat() ?: 0F,
                                isRated = data.orderRate?.orderUserRate != null
                            )
                        },
                        store = mapStore(data),
                        products = with(data.order) {
                            items.map { item ->
                                val details =
                                    item.itemDetail?.let { parseItemDetails(item.itemDetail) }
                                ProductUiState(
                                    id = item.id,
                                    name = item.name,
                                    image = handleImageUrl(item.imageURL),
                                    quantity = item.quantity,
                                    totalPrice = details?.price?.roundToInt() ?: 0,
                                    description = getDescriptionFromDetails(details) ?: ""
                                )
                            }
                        }
                    )
                }
            }
        }
        emit(uiStae)
    }.flowOn(dispatcher)

    private fun mapStore(order: HistoryOrderDetails): StoreUiState {
        val orderType = OrderType.Type.fromType(order.order.orderType) ?: OrderType.Type.FOOD
        return if (orderType == OrderType.Type.FOOD && order.store != null)
            with(order.store) {
                StoreUiState(
                    name = fullName,
                    rate = rate.toString(),
                    image = profilePictureURL?.let { url -> imageIdentityURL.plus(url) }
                )
            }
        else StoreUiState(
            nameRes = orderType.nameResId,
            isRealStore = false
        )

    }

    private fun mapAddress(order: HistoryOrderDetails): AddressUiState {
        val orderType = OrderType.Type.fromType(order.order.orderType) ?: OrderType.Type.FOOD
        return AddressUiState(
            from = if (orderType in arrayOf(OrderType.Type.FOOD, OrderType.Type.PACKAGE)) {
                order.order.pickupGeoLocation
            } else {
                wrapper.getString(orderType.nameResId)
            },
            to = order.order.dropOffGeoLocation
        )
    }

    private fun getDescriptionFromDetails(detailsModel: ItemDetailsModel?): String? {
        return detailsModel?.let { details ->
            var result = ""

            //Attach note, then new line
            details.note?.let { result = result.plus(it).plus("\n") }

            //calculate additions as strings separated by commas
            val additionsResult = if (!details.additions.isNullOrEmpty()) {
                var additions = ""
                details.additions!!.forEach {
                    additions += it.localizedName?.getName()?.plus(",")
                }
                additions.drop(1)
            } else null

            //Then if there is any additions, add them to details result then attach new line.
            if (!additionsResult.isNullOrEmpty()) {
                result = result.plus(additionsResult).plus("\n")
            }


            //calculate options as strings separated by commas
            val optionsResult = if (!details.options.isNullOrEmpty()) {
                var options = ""
                details.options!!.forEach {
                    options += it.localizedName?.getName()?.plus(",")
                }
                options.drop(1)
            } else null
            //Then if there is any options, add them to details result then attach new line.
            if (!optionsResult.isNullOrEmpty()) {
                result = result.plus(optionsResult).plus("\n")
            }


            //calculate removes as strings separated by commas
            val removedResult = if (!details.removes.isNullOrEmpty()) {
                var removes = ""
                details.removes!!.forEach {
                    removes += it.localizedName?.getName()?.plus(",")
                }
                removes.drop(1)
            } else null

            //Then if there is any removes, add them to details result.
            if (!removedResult.isNullOrEmpty()) {
                result = result.plus(removedResult)
            }

            //trim any over lines
            result.trim()
        }
    }


    private fun mapPaymentType(type: Int): Int {
        return if (type == PaymentType.Cash) R.string.paid_with_cash2 else R.string.electronic
    }

    private fun parseItemDetails(itemDetail: String): ItemDetailsModel? {
        val type: Type = object : TypeToken<ItemDetailsModel>() {}.type
        return try {
            Gson().fromJson(itemDetail, type)
        } catch (e: Exception) {
            ItemDetailsModel()
        }
    }

}