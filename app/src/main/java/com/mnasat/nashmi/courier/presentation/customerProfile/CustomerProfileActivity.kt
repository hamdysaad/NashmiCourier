package com.mnasat.nashmi.courier.presentation.customerProfile

import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityCustomerProfileBinding
import com.mnasat.nashmi.courier.presentation.MainActivityViewModel
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseActivity
import com.mnasat.nashmi.courier.presentation.models.BuyerInfoModel
import com.mnasat.nashmi.courier.presentation.utiles.ARG_BUYER_INFO
import com.mnasat.nashmi.courier.presentation.utiles.ARG_ORDER_ID
import org.koin.androidx.viewmodel.ext.android.viewModel

class CustomerProfileActivity : CourierAppBaseActivity<ActivityCustomerProfileBinding>() {

    private var buyerInfoModel: BuyerInfoModel? = null

    private val mainActivityVM: MainActivityViewModel by viewModel()

    override val layoutRes: Int
        get() = R.layout.activity_customer_profile

    override fun initUI(savedInstanceState: Bundle?) {

        getPassedArgs()

        addListeners()

        addObservers()

        updateUI()

    }

    private fun addObservers() {
        mainActivityVM.mLDDriverStateResponse.observe(this, { response ->
            hideDialogLoading()
            response?.driverOrderResponse?.driverStatuesOrder?.buyerInfo?.let { user ->
                buyerInfoModel = BuyerInfoModel.copy(user)
                updateUI()
            }
        })
    }

    private fun updateUI() {
        buyerInfoModel?.let {
            binding?.model = it
        }
    }


    private fun getPassedArgs() {
        intent.getParcelableExtra<BuyerInfoModel>(ARG_BUYER_INFO)?.let {
            buyerInfoModel = it
            return
        }

        intent.getStringExtra(ARG_ORDER_ID)?.let { orderId ->
            mainActivityVM.getDriverStates(orderId)
            showDialogLoading()
        }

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

        fun start(context: Context?, orderId: String) {
            context?.startActivity(Intent(context, CustomerProfileActivity::class.java).apply {
                putExtra(ARG_ORDER_ID, orderId)
            })
        }
    }


}