package com.mnasat.nashmi.courier.presentation.rate

import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityRateBinding
import com.mnasat.nashmi.courier.domain.models.requests.RateUserRequest
import com.mnasat.nashmi.courier.presentation.MainActivityViewModel
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseActivity
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.models.RateInfo
import com.mnasat.nashmi.courier.presentation.utiles.ORDER_DETAILS
import org.koin.androidx.viewmodel.ext.android.viewModel

class RateActivity : CourierAppBaseActivity<ActivityRateBinding>() {

    val mainActivityViewModel: MainActivityViewModel by viewModel()

    var orderModel: OrderModel? = null


    override val layoutRes: Int
        get() = R.layout.activity_rate

    override fun initUI(savedInstanceState: Bundle?) {

        getPassedArgs()

    }

    private fun getPassedArgs() {
        orderModel = OrderModel.toOrderModel(intent.getStringExtra(ORDER_DETAILS))  
    }

    private fun callRateUser(rateInfo: RateInfo) {
        val rateUserModel =
            RateUserRequest()
        rateUserModel.let {
            it.value = rateInfo.rate
            it.comment = rateInfo.notes
      //      it.orderId = orderId
        //    it.userId = userId

        }.apply {
            mainActivityViewModel.rateUser(rateUserModel)
        }

    }

    companion object {

        fun start(context: Context?, orderModel: OrderModel? = null) {

            context?.startActivity(
                Intent(context, RateActivity::class.java).apply {
                    orderModel?.let { putExtra(ORDER_DETAILS, it.toString()) }
                })
        }
    }
}