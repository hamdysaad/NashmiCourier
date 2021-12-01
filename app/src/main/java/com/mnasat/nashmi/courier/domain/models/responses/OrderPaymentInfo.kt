package com.mnasat.nashmi.courier.domain.models.responses

import android.content.Context
import android.os.Build
import android.os.Parcelable
import android.view.View
import androidx.annotation.RequiresApi
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.models.PaymentType
import com.mnasat.nashmi.courier.presentation.utiles.OrderType
import com.mnasat.nashmi.courier.presentation.utiles.PriceRanges
import kotlinx.android.parcel.Parcelize


@Parcelize
class OrderPaymentInfo(
    var paymentMethod: Int?,
    var orderType: Int?,
    var estimatingOrderPrice: Int?,
    var deliverFee: Float?,
    var userTips: Float = 0f,
    var isPaid: Boolean,
    var orderTotal: Float?,
    var cashFromCustomer : Float? = 0f,
    var cashToStore : Float? = 0f,
    var showPaymentStatues : Boolean = true
) : Parcelable {

    fun getDeliveryFee(context: Context): String {
        return if (deliverFee != null)
            if (deliverFee!! > 0.0)
                return (deliverFee?.plus(userTips)).toString().plus(" ").plus(context.getString(R.string.sar))
            else
                (context.getString(R.string.to_be_determined))
        else
            (context.getString(R.string.to_be_determined))
    }


    fun getPaymentType(context: Context): String {
        return when (paymentMethod) {
            PaymentType.Cash -> context.getString(R.string.paid_with_cash2)
            PaymentType.NWallet -> context.getString(R.string.electronic)
            PaymentType.Online -> context.getString(R.string.electronic)
            else -> context.getString(R.string.paid_with_cash2)
        }
    }

     fun getPaymentStatues(context: Context): String {
        return if (isPaid)
            context.getText(R.string.paid).toString()
        else
            context.getText(R.string.not_paid).toString()
    }

     fun getPaymentStatuesColor(context: Context): Int {
        return if (isPaid)
            ContextCompat.getColor(context, R.color.green)
        else
            ContextCompat.getColor(context, R.color.red_new)
    }

     fun showPaymentStatues(): Int {
        return if ((paymentMethod ==  PaymentType.Online || paymentMethod ==PaymentType.NWallet) && showPaymentStatues)
            View.VISIBLE
        else
            View.GONE
    }

    fun getToStoreValue(context: Context): String {
        return if (orderType == OrderType.FOOD.type) {
            if (paymentMethod==PaymentType.Cash )
                cashToStore.toString().plus(" ").plus(context.getString(R.string.sar))
            else
                context.getString(R.string.nothing)
        } else ""
    }

    fun getFromUserValue(context: Context): String {
        return if (orderType == OrderType.FOOD.type) {
            if (paymentMethod == PaymentType.Cash)
                return cashFromCustomer.toString().plus(" ").plus(context.getString(R.string.sar))
            else
                context.getString(R.string.nothing)
        } else ""
    }

    fun getOrderPriceRange(context: Context): String {
            return when (estimatingOrderPrice) {
                PriceRanges.RangeA -> context.getString(R.string.less_than_100_sar)
                PriceRanges.RangeB -> context.getString(R.string._100_200_sar)
                PriceRanges.RangeC -> context.getString(R.string._200_400_sar)
                else -> context.getString(R.string.more_than_400_sar)
            }
    }


    fun isOrderPriceRangeVisible(): Int {
        return if (orderType in listOf(
                OrderType.NORMAL.type,
                OrderType.GROCERY.type,
                OrderType.PHARMACY.type
            )
        ) View.VISIBLE
        else
            View.GONE
    }

    fun isPaidToStoreAndFromClientVisible(): Int {
        return if (orderType in listOf(
                OrderType.FOOD.type,
                OrderType.MERCHANT.type
            )
        ) View.VISIBLE
        else
            View.GONE
    }


    fun controlVisibilityContainers(
        cashFromUserContainer: ConstraintLayout,
        cashToStoreContainer: ConstraintLayout,
        estimatedCostContainer: ConstraintLayout,
        lastDelimiter : View
    ) {
        when (orderType) {
            OrderType.FOOD.type -> {
                cashFromUserContainer.visibility = View.VISIBLE
                cashToStoreContainer.visibility = View.VISIBLE
                estimatedCostContainer.visibility = View.INVISIBLE
                lastDelimiter.visibility = View.VISIBLE
            }

            OrderType.NORMAL.type, OrderType.GROCERY.type, OrderType.PHARMACY.type -> {
                cashFromUserContainer.visibility = View.INVISIBLE
                cashToStoreContainer.visibility = View.GONE
                estimatedCostContainer.visibility = View.VISIBLE
                lastDelimiter.visibility = View.VISIBLE
            }
            else -> {  /// other orders
                cashFromUserContainer.visibility = View.GONE
                cashToStoreContainer.visibility = View.GONE
                estimatedCostContainer.visibility = View.GONE
                lastDelimiter.visibility = View.GONE
            }

        }

    }


}
