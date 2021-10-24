package com.mnasat.nashmi.courier.presentation.customerProfile

import android.content.Context
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityAttachInvoiceBinding
import com.mnasat.nashmi.courier.databinding.ActivityCustomerProfileBinding
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseActivity

class CustomerProfileActivity : CourierAppBaseActivity<ActivityCustomerProfileBinding>() {


    companion object {

        fun start(context: Context?) {
            context?.startActivity(Intent(context, CustomerProfileActivity::class.java))
        }
    }

    override val layoutRes: Int
        get() = R.layout.activity_customer_profile

    override fun initUI(savedInstanceState: Bundle?) {
    }
}