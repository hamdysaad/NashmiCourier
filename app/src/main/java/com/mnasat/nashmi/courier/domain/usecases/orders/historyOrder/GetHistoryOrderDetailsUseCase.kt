package com.mnasat.nashmi.courier.domain.usecases.orders.historyOrder

import android.view.View
import base.shgardi.basestructure.data_layer.wrappers.resourceswrapper.ResourcesWrapper
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.datasource.remote.orders.order_history_details.HistoryOrderDetails
import com.mnasat.nashmi.courier.data.repositories.orders.OrdersRepository
import com.mnasat.nashmi.courier.presentation.invoiceorder.historyorderdetails.AddressUiState
import com.mnasat.nashmi.courier.presentation.invoiceorder.historyorderdetails.InvoiceUiState
import com.mnasat.nashmi.courier.presentation.invoiceorder.historyorderdetails.OrderUiState
import com.mnasat.nashmi.courier.presentation.invoiceorder.historyorderdetails.ProductUiState
import com.mnasat.nashmi.courier.presentation.invoiceorder.historyorderdetails.StoreUiState
import com.mnasat.nashmi.courier.presentation.invoiceorder.historyorderdetails.UserUiState
import com.mnasat.nashmi.courier.presentation.models.ItemDetailsModel
import com.mnasat.nashmi.courier.presentation.models.PaymentType
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils.DATE_WITH_DASHES_FORMAT
import com.mnasat.nashmi.courier.presentation.utiles.OrderStateEnum
import com.mnasat.nashmi.courier.presentation.utiles.handleImageUrl
import com.mnasat.nashmi.courier.presentation.utiles.roundDecimal
import com.shgardi.basecore.data.IoDispatcher
import com.shgardi.basecore.data.OrderType
import com.shgardi.basecore.data.utils.images.imageCatalogUrl
import com.shgardi.basecore.data.utils.images.imageIdentityURL
import com.shgardi.basecore.data.utils.images.imageOrderingURL
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.lang.reflect.Type
import javax.inject.Inject
import kotlin.math.roundToInt


class GetHistoryOrderDetailsUseCase @Inject constructor(
    private val ordersRepository: OrdersRepository,
    private val wrapper: ResourcesWrapper,
    @IoDispatcher private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) {

    suspend operator fun invoke(orderId: String) = flow {
        val orderDetails = ordersRepository.getHistoryOrderDetails(orderId)
        val uiStae = orderDetails.map { data ->
            data?.order?.let { order ->
                with(order) {
                    OrderUiState(
                        orderId = id,
                        orderNumber = orderNumber,
                        orderType = OrderType.Type.fromType(
                            orderType
                        ) ?: OrderType.Type.FOOD,
                        status = OrderStateEnum.getHistoryOrderStatus(
                            orderStatus
                        ),
                        payment = mapPaymentType(paymentType),
                        date = DateUtils.convertServerDateWithFormat(
                            date, DateUtils.simpleDateFormat(DATE_WITH_DASHES_FORMAT)
                        ),
                        time = DateUtils.convertServerDateWithFormat(
                            date, DateUtils.simpleDateFormat(DateUtils.TIME_12_FORMAT)
                        ),
                        address = mapAddress(data),
                        invoice = InvoiceUiState(
                            invoiceImage = invoiceImageURL?.let { url ->
                                imageOrderingURL.plus(
                                    url
                                )
                            },
                            cashFromCustomerUi = cashFromCustomer.toFloat(),
                            cashToStoreUi = (if (cashToStore < 0.0) 0.0 else cashToStore).roundDecimal()
                                .toFloat(),
                            deliveryFees = deliveryFee.toFloat(),
                            tips = extraFee.roundDecimal().toFloat(),
                            estimatingOrderPrice = estimatingOrderPrice,
                            profit = driverProfit,
                            walletAction = walletAction
                        ),
                        user = with(data.user) {
                            UserUiState(
                                id = id,
                                name = fullName,
                                image = profilePictureURL?.let { url ->
                                    imageIdentityURL.plus(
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
                                    description = getDescriptionFromDetails(details) ?: "",
                                    skuSize = details?.skus?.get(0)?.localizedName?.getName() ?: "",
                                    priceVisibility = if (data.order.orderType == OrderType.FOOD) View.VISIBLE else View.GONE
                                )
                            }
                        },
                        orderType_2 = orderType
                    )
                }
            }
        }
        emit(uiStae)
    }.flowOn(dispatcher)

    private fun mapStore(order: HistoryOrderDetails): StoreUiState {
        val orderType = OrderType.Type.fromType(order.order.orderType) ?: OrderType.Type.FOOD
        return if ((orderType in setOf(OrderType.Type.FOOD,OrderType.Type.SHIPMENT_SERVICE)
                )&& order.store != null) with(order.store) {
            StoreUiState(name = fullName,
                rate = rate.toString(),
                image = profilePictureURL?.let { url -> imageCatalogUrl.plus(url) })
        }
        else StoreUiState(
            nameRes = orderType.nameResId, isRealStore = false
        )

    }

    private fun mapAddress(order: HistoryOrderDetails): AddressUiState {
        val orderType = OrderType.Type.fromType(order.order.orderType) ?: OrderType.Type.FOOD
        return AddressUiState(
            from = if (orderType in arrayOf(
                    OrderType.Type.FOOD, OrderType.Type.PACKAGE, OrderType.Type.NORMAL
                )
            ) {
                order.order.pickupGeoLocation
            } else {
                wrapper.getString(orderType.nameResId)
            }, to = order.order.dropOffGeoLocation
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
        return when (type) {
            PaymentType.Cash -> R.string.paid_with_cash2
            PaymentType.NWallet -> R.string.paid_with_elctronic_wallet
            else -> R.string.electronic
        }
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