package com.mnasat.nashmi.courier.presentation.customerProfile

import android.content.Context
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import base.shgardi.basestructure.base.authentication.loginWithPassword.AbstractLoginWithPasswordActivity
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityAttachInvoiceBinding
import com.mnasat.nashmi.courier.databinding.ActivityCustomerProfileBinding
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseActivity
import com.mnasat.nashmi.courier.presentation.models.BuyerInfoModel
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.utiles.ARG_BUYER_INFO
import com.mnasat.nashmi.courier.presentation.utiles.ORDER_DETAILS

class CustomerProfileActivity : CourierAppBaseActivity<ActivityCustomerProfileBinding>() {

    private var buyerInfoModel: BuyerInfoModel? = null

    override val layoutRes: Int
        get() = R.layout.activity_customer_profile

    override fun initUI(savedInstanceState: Bundle?) {

        getPassedArgs()

        addListeners()

        setInfo()

    }

    private fun setInfo() {
        binding?.model = buyerInfoModel
    }


    private fun getPassedArgs() {
        buyerInfoModel = intent.getParcelableExtra(ARG_BUYER_INFO)
    }

    private fun addListeners() {

        binding?.cancel?.setOnClickListener {
            finish()
        }
    }

    companion object {

        fun start(context: Context?, buyerInfoModel: BuyerInfoModel) {
            context?.startActivity(Intent(context, CustomerProfileActivity::class.java).apply {
                putExtra(ARG_BUYER_INFO, buyerInfoModel)

            })
        }
    }


}