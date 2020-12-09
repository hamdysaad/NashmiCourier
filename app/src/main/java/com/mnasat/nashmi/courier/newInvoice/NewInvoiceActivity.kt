package com.mnasat.nashmi.courier.newInvoice

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import base.shgardi.basestructure.data_layer.Status
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.PaymentType
import com.mnasat.nashmi.courier.databinding.ActivityNewInvoiceBinding
import com.mnasat.nashmi.courier.newInvoice.model.CustomDetails
import com.mnasat.nashmi.courier.newInvoice.model.Order
import com.mnasat.nashmi.courier.revamp.order.OrderType
import com.mnasat.nashmi.courier.utilis.IS_RUNNING
import com.mnasat.nashmi.courier.utilis.ORDER_ID
import com.mnasat.nashmi.courier.utilis.round
import kotlinx.android.synthetic.main.new_invoice_details_card.*
import org.koin.androidx.viewmodel.ext.android.viewModel
import timber.log.Timber
import kotlin.math.abs

class NewInvoiceActivity : AppCompatActivity() {

    val viewModel: NewInvoiceViewModel by viewModel()

    lateinit var binding: ActivityNewInvoiceBinding

    var order = Order()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityNewInvoiceBinding.inflate(layoutInflater)
        setContentView(binding.root)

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
                    val result = handleDifferentScenarios()
                    Timber.e("customDetails is deliveryFee ${result?.deliveryFee} to ${result?.toStore} from ${result?.formCustomer} debt ${result?.shgardiDebt}")
                    binding.customDetails = result

                }
                else -> {

                }
            }
        })


    }


    fun handleDifferentScenarios(): CustomDetails? {
        val listOfCases = arrayListOf<Case>()

        // case normal cash
        listOfCases.add(Case(condition = order.orderType in listOf(OrderType.NORMAL.type, OrderType.PACKAGE.type, OrderType.GROCERY.type
                , OrderType.PHARMACY.type, OrderType.MERCHANT.type) && order.isCash(),
                value = CustomDetails(shgardiDebt = calculateShgardiDebt(),
                        deliveryFee = getDeliveryFee(order.deliveryFee)?.sar(),
                        toStore = order.price.toString().sar(),
                        formCustomer = order.finalTotal.toString().sar())))

        //case normal online
        listOfCases.add(Case(condition = (order.orderType in listOf(OrderType.NORMAL.type, OrderType.PACKAGE.type, OrderType.GROCERY.type
                , OrderType.PHARMACY.type, OrderType.MERCHANT.type)) && order.isOnline(),
                value = CustomDetails(toStore = order.price.toString().sar(),
                        formCustomer = "0".sar(),
                        deliveryFee = getDeliveryFee(order.deliveryFee + order.extraFee + order.extraStoreFee)?.sar(),
                        shgardiDebt = calculateShgardiDebt(order.deliveryFee + order.price))))


        // case system integration cash
        listOfCases.add(Case(condition = order.orderType == OrderType.SYSTEM_INTEGRATION.type && order.isCash(),
                value = CustomDetails(
                        toStore = order.price.toString().sar(),
                        formCustomer = order.finalTotal.toString().sar(),
                        deliveryFee = getDeliveryFee(order.deliveryFee)?.sar(),
                        shgardiDebt = calculateShgardiDebt()
                )))

        // case system integration online

        listOfCases.add(Case(condition = order.orderType == OrderType.SYSTEM_INTEGRATION.type && order.isOnline(),
                value = CustomDetails(
                        toStore = if (order.price <= 0.0) getString(R.string.paid) else order.price.toString().sar(),
                        formCustomer = if (order.finalTotal <= 0.0) getString(R.string.paid) else order.finalTotal.toString().sar(),
                        deliveryFee = getDeliveryFee(order.deliveryFee + order.extraFee + order.extraStoreFee)?.sar(),
                        shgardiDebt = calculateShgardiDebt()
                )) {
            tvFromCustomerStatic.text = getString(R.string.paid_through_wallet_to_store)
        })
        // else
        listOfCases.add(Case(condition = true,
                value = CustomDetails(
                        toStore = order.price.toString().sar(),
                        formCustomer = order.finalTotal.toString().sar(),
                        deliveryFee = getDeliveryFee(order.deliveryFee)?.sar(),
                        shgardiDebt = calculateShgardiDebt()
                )))

        val caseHandler = CaseScenarioHandler(listOfCases)

        return caseHandler.getValue() as? CustomDetails?
    }


//
//    fun setPickupText(): String? {
//        val listOfCases = arrayListOf<Case>()
//
//        listOfCases.add(Case(condition = order.orderType == OrderType.GROCERY.type, value = getString(R.string.nearest_grocery)))
//        listOfCases.add(Case(condition = order.orderType == OrderType.PHARMACY.type, value = getString(R.string.nearest_pharmacy)))
//
//        // handle generic cases
//        listOfCases.add(Case(condition = true, value = order.pickupGeoLocation))
//
//        val caseHandler = CaseScenarioHandler(listOfCases)
//
//        return caseHandler.getValue() as? String?
//
//    }


    fun Order.payment(): String? {
        return when (this.paymentType) {
            PaymentType.Cash -> getString(R.string.paid_with_cash2)
            PaymentType.NWallet -> getString(R.string.paid_with_wallet2)
            PaymentType.Online -> getString(R.string.paid_with_bank2)
            else -> getString(R.string.paid_with_cash2)
        }


    }

    fun calculateShgardiDebt(value: Double? = null): String? {

        val shgardiDebt = value?.toFloat()
                ?: round((order.deliveryFee - (order.promoDiscount + order.deliveryFeeAfterDiscount)).toFloat(), 2).toFloat()
        if (shgardiDebt.compareTo(0f) == 0) return null

        val debt = abs(shgardiDebt ?: 0f)

        return if (debt ?: 0f > 0f)
            String.format(getString(R.string.fee_added_to_wallet), debt) else String.format(getString(R.string.fee_removed_from_wallet), debt)

    }

    fun getDeliveryFee(value: Double? = order.deliveryFee): String? {
        return String.format(getString(R.string.total_delivery_fee), value.toString())
    }

    fun String.sar(): String? {
        return "$this ${getString(R.string.sar)}"
    }

    fun Order.isOnline(): Boolean {
        return this.paymentType in listOf(PaymentType.NWallet, PaymentType.Bank)
    }

    fun Order.isCash(): Boolean {
        return this.paymentType == PaymentType.Cash
    }


}