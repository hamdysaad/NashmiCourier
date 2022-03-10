package com.mnasat.nashmi.courier.presentation.rate

import android.app.Activity
import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import base.shgardi.basestructure.app_base.data.AppErrorBaseResponse
import base.shgardi.basestructure.base.authentication.login.UserType
import base.shgardi.basestructure.data_layer.DataLayerFactory
import base.shgardi.basestructure.presentation.rate.OrderType
import base.shgardi.basestructure.presentation.rate.RateOrderBottomSheetFragment
import base.shgardi.basestructure.presentation.rate.UnratedOrderModel
import com.google.gson.Gson
import com.mnasat.nashmi.courier.data.remote.ApiManager
import com.mnasat.nashmi.courier.domain.models.responses.LastUnratedOrder
import com.mnasat.nashmi.courier.presentation.rate.rateuser.RateUserActivity
import org.koin.core.KoinComponent

class CheckUnratedOrdersService(val context: AppCompatActivity) :
    KoinComponent {


    init {
        DataLayerFactory.withDeferred {
            ApiManager().networkInterface.getLastUnratedOrderAsync()
        }.addOnSuccess {
            it?.response?.let { order -> openLastRateOrderActivity(order) }
        }.addOnError {

        }.addOnFetchErrorFromBody {
            try {
                Gson().fromJson(it, AppErrorBaseResponse::class.java).getError()
            } catch (ex: Exception) {
                "An error occurred"
            }
        }.run()


    }


    private fun openLastRateOrderActivity(order: LastUnratedOrder) {

        RateOrderBottomSheetFragment.show(
            context.supportFragmentManager,
            true,
            UnratedOrderModel(
                orderId = order.orderId ?: "",
                orderNumber = order.orderNumber ?: "",
                orderType = OrderType.Type.fromType(order.orderType ?: 0) ?: OrderType.Type.FOOD,
                raterUserType = UserType.DRIVER,
                user = UnratedOrderModel.User(
                    id = order.userId ?: "",
                    name = order.userName ?: "",
                    userType = UserType.USER,
                    raterUserType = UserType.DRIVER,
                    image = order.userProfilePictureUrl
                )

            )
        )

    }


}