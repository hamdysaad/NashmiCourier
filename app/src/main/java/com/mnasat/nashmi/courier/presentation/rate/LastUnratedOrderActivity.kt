package com.mnasat.nashmi.courier.presentation.rate

import android.content.Context
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.mnasat.nashmi.courier.domain.models.responses.LastUnratedOrder
import com.mnasat.nashmi.courier.presentation.models.BuyerInfoModel
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.utiles.ORDER_DETAILS

@Deprecated("")
class LastUnratedOrderActivity : RateActivity() {

    var lastUnRatedOrder: LastUnratedOrder? = null

    override fun getPassedArgs() {
        lastUnRatedOrder = intent.getParcelableExtra(ORDER_DETAILS)

        orderModel = OrderModel().apply {
            id = lastUnRatedOrder?.orderId
            orderNumber = lastUnRatedOrder?.orderNumber
            buyerInfo = BuyerInfoModel(
                id = lastUnRatedOrder?.userId,
                fullName = lastUnRatedOrder?.userName,
                profilePictureUrl = lastUnRatedOrder?.userProfilePictureUrl
            )
        }

    }

    companion object {

        fun start(context: Context?, order: LastUnratedOrder) {

//            context?.startActivity(
//                Intent(context, LastUnratedOrderActivity::class.java).apply {
//                    putExtra(ORDER_DETAILS, order)
//                })
        }
    }
}