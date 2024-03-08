package com.mnasat.nashmi.courier.domain.models.responses

import android.content.Context
import android.graphics.drawable.Drawable
import android.os.Parcelable
import android.view.View
import android.widget.LinearLayout
import androidx.annotation.Keep
import androidx.core.content.ContextCompat
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.home.runningorders.DeliveryType
import com.mnasat.nashmi.courier.presentation.models.OrderStatus
import com.mnasat.nashmi.courier.presentation.models.PaymentType
import com.mnasat.nashmi.courier.presentation.utiles.OrderType
import com.mnasat.nashmi.courier.presentation.utiles.PriceRanges
import kotlinx.android.parcel.Parcelize

@Keep
@Parcelize
class OrderPaymentInfo(
    var paymentMethod: Int?,
    var orderType: Int?,
    var estimatingOrderPrice: Int?,
    var deliverFee: Float?,
    var userTips: Float = 0f,
    var isPaid: Boolean,
    var cashFromCustomer: Float? = 0f,
    var cashToStore: Float? = 0f,
    var showPaymentStatues: Boolean = true,
    var isOrderRunning: Boolean = false,
    var orderStatus: Int? = OrderStatus.ASSIGNING_DRIVER,
    val deliveryType: Int? = DeliveryType.ByShgardi.value,
    val storeExtraFee: Double = 0.0

) : Parcelable {

    fun getDeliveryFee(context: Context): String {
        if (deliverFee == null || deliverFee!! <= 0.0)
            return context.getString(R.string.to_be_determined)
        return if (isOrderRunning)
            deliverFee?.toString().toString()
        else
            deliverFee?.plus(userTips)?.plus(storeExtraFee.toFloat()).toString()
    }


    fun getPaymentType(context: Context): String {
        return when (paymentMethod) {
            PaymentType.Cash -> context.getString(R.string.paid_with_cash2)
            PaymentType.NWallet -> context.getString(R.string.wallet)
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
        return if ((paymentMethod == PaymentType.Online || paymentMethod == PaymentType.NWallet) && showPaymentStatues)
            View.VISIBLE
        else
            View.GONE
    }

    fun getToStoreValue(context: Context): String {
        return if (orderType in listOf(
                com.shgardi.basecore.data.OrderType.FOOD,
                com.shgardi.basecore.data.OrderType.Logistic,
                com.shgardi.basecore.data.OrderType.ShipmentServes
            )
        ) {
            if (paymentMethod == PaymentType.Cash)
                if (cashToStore == 0f)
                    context.getString(R.string.nothing)
                else
                    cashToStore.toString()
            else
                context.getString(R.string.nothing)
        } else ""
    }

    fun getFromUserValue(context: Context): String {
        return if (orderType == OrderType.FOOD.type) {
            if (paymentMethod == PaymentType.Cash)
                return cashFromCustomer.toString()
            else
                context.getString(R.string.nothing)
        } else ""
    }

    fun getCurrencyCashFromCustomerVisibility() = cashFromCustomer != 0.0f

    fun getCurrencyCashToStoreVisibility() = cashToStore != 0.0f

    fun getCurrencyDeliveryFeesVisibility() = deliverFee != 0.0f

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

    fun getDoubleRewardVisibility(): Int {
        if (deliveryType == DeliveryType.ByShgardiManualAssign.value)
            return View.VISIBLE

        return View.GONE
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
        cashFromUserContainer: LinearLayout,
        cashToStoreContainer: LinearLayout,
        estimatedCostContainer: LinearLayout
    ) {
        when (orderType) {
            OrderType.FOOD.type -> {
                cashFromUserContainer.visibility = View.VISIBLE
                cashToStoreContainer.visibility = View.VISIBLE
                estimatedCostContainer.visibility = View.INVISIBLE
            }

            OrderType.NORMAL.type, OrderType.GROCERY.type, OrderType.PHARMACY.type -> {
                cashFromUserContainer.visibility = View.INVISIBLE
                cashToStoreContainer.visibility = View.GONE
                estimatedCostContainer.visibility = View.VISIBLE
            }

            else -> {  /// other orders
                cashFromUserContainer.visibility = View.GONE
                cashToStoreContainer.visibility = View.GONE
                estimatedCostContainer.visibility = View.GONE
            }

        }

    }

    fun getDiamondVisibility() = userTips > 0

    fun getPaymentTypeColor(context: Context): Int {
        return when (paymentMethod) {
            PaymentType.Cash -> ContextCompat.getColor(context, R.color.beige)
            PaymentType.NWallet -> ContextCompat.getColor(context, R.color.bubbles)
            PaymentType.Online -> ContextCompat.getColor(context, R.color.bubbles)
            else -> ContextCompat.getColor(context, R.color.beige)
        }
    }

    fun getPaymentTypeIcon(context: Context): Drawable? {
        return when (paymentMethod) {
            PaymentType.Cash -> ContextCompat.getDrawable(context, R.drawable.ic_cash)
            PaymentType.NWallet -> ContextCompat.getDrawable(context, R.drawable.ic_electroinc)
            PaymentType.Online -> ContextCompat.getDrawable(context, R.drawable.ic_electroinc)
            else -> ContextCompat.getDrawable(context, R.drawable.ic_cash)
        }
    }

    fun getTipsVisibility() = if (isOrderRunning) View.VISIBLE else View.GONE

    fun getTips(context: Context) =
        "+ ".plus(userTips.toString()).plus(" ").plus(context.getString(R.string.rs))

    fun paymentTypeVisibility(): Boolean =
        ((orderType == OrderType.Logistic.type || orderType == OrderType.ShipmentServes.type)
                && paymentMethod == PaymentType.Cash && cashFromCustomer == 0.0f)
}
