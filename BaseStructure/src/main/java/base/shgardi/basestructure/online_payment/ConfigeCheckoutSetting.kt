package base.shgardi.basestructure.online_payment

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.fragment.app.Fragment
import base.shgardi.basestructure.App
import base.shgardi.basestructure.base.FlavorType
import com.oppwa.mobile.connect.checkout.dialog.CheckoutActivity
import com.oppwa.mobile.connect.checkout.meta.CheckoutCardBrandsDisplayMode
import com.oppwa.mobile.connect.checkout.meta.CheckoutSettings
import com.oppwa.mobile.connect.checkout.meta.CheckoutSkipCVVMode
import com.oppwa.mobile.connect.checkout.meta.CheckoutStorePaymentDetailsMode
import com.oppwa.mobile.connect.exception.PaymentError
import com.oppwa.mobile.connect.provider.Connect
import com.oppwa.mobile.connect.provider.Transaction
import com.oppwa.mobile.connect.provider.TransactionType
import timber.log.Timber
import java.util.*
import kotlin.collections.LinkedHashSet


open class ConfigeCheckoutSetting(
    val fragment: Fragment?,
    val vm: OnlinePaymnetVM?,
    val checkoutId: String,
    val context: Context?,
    val activity: Activity?,
    val schema: String?,
    val brand: HyperPayMethodType? = HyperPayMethodType.DEFAULT,
    val onErrorCallback: (String?) -> Unit) {

    init { init() }

    fun init() {
        initConfig()
    }

    open fun initConfig() {
        val context = context ?: return

        val paymentBrands: MutableSet<String> = LinkedHashSet()

        when (brand) {
            HyperPayMethodType.VisaMaster -> {
                paymentBrands.add("VISA")
                paymentBrands.add("MASTER")
            }
            HyperPayMethodType.Mada -> {
                paymentBrands.add("MADA")
            }
            else -> {
                paymentBrands.add("VISA")
                paymentBrands.add("MASTER")
                paymentBrands.add("MADA")
            }
        }

        val checkoutSettings = CheckoutSettings(checkoutId, paymentBrands, if (App.appInstance?.getBuildType() != FlavorType.PROD) Connect.ProviderMode.TEST else Connect.ProviderMode.LIVE)
        checkoutSettings.isTotalAmountRequired = true
        checkoutSettings.skipCVVMode = CheckoutSkipCVVMode.NEVER
        checkoutSettings.cardBrandsDisplayMode = CheckoutCardBrandsDisplayMode.SEPARATE
        checkoutSettings.storePaymentDetailsMode = CheckoutStorePaymentDetailsMode.PROMPT
        checkoutSettings.shopperResultUrl = "${schema}://result"
        checkoutSettings.locale = Locale.getDefault().language

        // Set shopper result URL
        val intent = checkoutSettings.createCheckoutActivityIntent(context)

        if(fragment == null)
            activity?.startActivityForResult(intent, CheckoutActivity.REQUEST_CODE_CHECKOUT)
        else
            fragment.startActivityForResult(intent, CheckoutActivity.REQUEST_CODE_CHECKOUT)
    }


    open fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {

        if (requestCode != CheckoutActivity.REQUEST_CODE_CHECKOUT) return

        Timber.e("resultCode $resultCode")

        when (resultCode) {
            CheckoutActivity.RESULT_OK -> {
                /* transaction completed */
                val transaction: Transaction? = data?.getParcelableExtra(CheckoutActivity.CHECKOUT_RESULT_TRANSACTION)

                /* resource path if needed */
                val resourcePath = data!!.getStringExtra(CheckoutActivity.CHECKOUT_RESULT_RESOURCE_PATH)
                if (transaction?.transactionType === TransactionType.SYNC) {
                    /* check the result of synchronous transaction */
                    vm?.checkPaymentChargeResult(resourcePath, checkoutId)

                } else {
                    /* wait for the asynchronous transaction callback in the onNewIntent() */
//                    vm.checkPaymentChargeResult(resourcePath, checkoutId)
                }
            }
            CheckoutActivity.RESULT_CANCELED -> {
            }

            CheckoutActivity.RESULT_ERROR -> {
                val error: PaymentError? = data?.getParcelableExtra(CheckoutActivity.CHECKOUT_RESULT_ERROR)
                onErrorCallback.invoke(null)
                Timber.e(error?.errorMessage)
            }
        }
    }

}