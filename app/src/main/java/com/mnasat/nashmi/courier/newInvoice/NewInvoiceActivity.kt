package com.mnasat.nashmi.courier.newInvoice

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import base.shgardi.basestructure.data_layer.Status
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.PaymentType
import com.mnasat.nashmi.courier.databinding.ActivityNewInvoiceBinding
import com.mnasat.nashmi.courier.newInvoice.model.Order
import com.mnasat.nashmi.courier.revamp.order.OrderType
import com.mnasat.nashmi.courier.utilis.IS_RUNNING
import com.mnasat.nashmi.courier.utilis.ORDER_ID
import com.mnasat.nashmi.courier.utilis.round
import org.koin.androidx.viewmodel.ext.android.viewModel

class NewInvoiceActivity : AppCompatActivity() {

    val viewModel: NewInvoiceViewModel by viewModel()

    lateinit var binding: ActivityNewInvoiceBinding

    var order = Order()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityNewInvoiceBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.activity = this@NewInvoiceActivity

        val orderId = intent?.getStringExtra(ORDER_ID)
        val isRunning = intent?.getBooleanExtra(IS_RUNNING, false)

        viewModel.getOrderDetails.value = Pair(orderId ?: "", isRunning ?: false)

        viewModel.orderDetails.observe(this@NewInvoiceActivity, Observer {
            when (it.status) {
                Status.LOADING -> {
                }
                Status.SUCCESS -> {
                    if (it.data?.response != null)
                        order = it.data?.response?.order ?: Order()
                }
                else -> {

                }
            }
        })


    }


    fun showShgardiDebt(): Double? {

        val listOfCases = arrayListOf<Case>()

        val shgardiDebt = round((order.deliveryFee - (order.promoDiscount + order.deliveryFeeAfterDiscount)).toFloat(), 2).toFloat()

        listOfCases.add(Case(condition = ((order.orderType in listOf(OrderType.SYSTEM_INTEGRATION.type, OrderType.SYSTEM_INTEGRATION_CASH.type))
                && order.price < 0.0), value = shgardiDebt))

        val caseHandler = CaseScenarioHandler(listOfCases)

        if (caseHandler.shouldShow())
            return caseHandler.getValue() as Double?

        return null
    }

    fun showPromoDiscount(): Double? {

        val listOfCases = arrayListOf<Case>()

        listOfCases.add(Case(condition = order.orderType != OrderType.SYSTEM_INTEGRATION.type && order.promoDiscount != 0.0, value = order.promoDiscount))

        val caseHandler = CaseScenarioHandler(listOfCases)

        if (caseHandler.shouldShow())
            return caseHandler.getValue() as Double?

        return null
    }

    fun showPrice(): String? {
        val listOfCases = arrayListOf<Case>()

        listOfCases.add(Case(condition = order.orderType == OrderType.INTEGRATION.type, value = order.finalTotal.toString()))
        listOfCases.add(Case(condition = order.orderType == OrderType.INTEGRATION.type
                , value = if (order.price <= -1) getString(R.string.to_be_determined) else order.price))
        listOfCases.add(Case(condition = order.orderType == OrderType.SYSTEM_INTEGRATION.type && order.price <= 0.0, value = getString(R.string.paid)))
        listOfCases.add(Case(condition = order.orderType == OrderType.FOOD.type && (order.paymentType in listOf(PaymentType.NWallet, PaymentType.Bank)), value = getString(R.string.order_paid_accept_it)))

        // set it to false
        listOfCases.add(Case(condition = order.orderType in listOf(OrderType.SERVE.type, OrderType.PACKAGE.type), value = null))


        val caseHandler = CaseScenarioHandler(listOfCases)

        if (caseHandler.shouldShow())
            return caseHandler.getValue() as String?

        return null
    }

    fun setPickupText(): String? {
        val listOfCases = arrayListOf<Case>()

        listOfCases.add(Case(condition = order.orderType == OrderType.GROCERY.type, value = getString(R.string.nearest_grocery)))
        listOfCases.add(Case(condition = order.orderType == OrderType.PHARMACY.type, value = getString(R.string.nearest_pharmacy)))
        listOfCases.add(Case(condition = true, value = order.pickupGeoLocation))

        val caseHandler = CaseScenarioHandler(listOfCases)

        if (caseHandler.shouldShow())
            return caseHandler.getValue() as String?

        return null
    }


    fun setPaymentText(paymentType: Int?): String? {
        return when (paymentType) {
            PaymentType.Cash -> getString(R.string.paid_with_cash2)
            PaymentType.NWallet -> getString(R.string.paid_with_wallet2)
            PaymentType.Online -> getString(R.string.paid_with_bank2)
            else -> getString(R.string.paid_with_cash2)
        }
    }


}