package base.shgardi.basestructure.online_payment

import android.content.Context
import android.content.Intent
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import base.shgardi.basestructure.App
import base.shgardi.basestructure.base.BaseActivity
import base.shgardi.basestructure.base.BaseFragment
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


open class ConfigCheckoutSettingV2 {


    private lateinit var onSuccessCallbacks: (resourcePath: String) -> Unit
    private lateinit var onCancelCallbacks: (resourcePath: String) -> Unit
    private lateinit var onErrorCallback: (String?) -> Unit
    private var schema: String? = null
    private var context: Context? = null
    private var activityResultLauncher: ActivityResultLauncher<Intent>? = null

    constructor(
        activity: BaseActivity<*>,
        schema: String?,
        onErrorCallback: (String?) -> Unit,
        onSuccessCallbacks: (resourcePath: String) -> Unit,
        onCancelCallbacks: (resourcePath: String) -> Unit
    ) {

        initConstructorParams(
            activity,
            schema,
            onErrorCallback,
            onSuccessCallbacks,
            onCancelCallbacks
        )


        activityResultLauncher =
            activity.registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
                onSdkResult(it)
            }
    }


    constructor(

        fragment: BaseFragment<*>,
        schema: String?,
        onErrorCallback: (String?) -> Unit,
        onSuccessCallbacks: (resourcePath: String) -> Unit,
        onCancelCallbacks: (resourcePath: String) -> Unit
    ) {

        initConstructorParams(
            fragment.context,
            schema,
            onErrorCallback,
            onSuccessCallbacks,
            onCancelCallbacks
        )

        activityResultLauncher =
            fragment.registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
                onSdkResult(it)
            }
    }


    open fun onSdkResult(
        it: ActivityResult
    ) {

        Timber.e("resultCode $it.resultCode}")

        val resultCode = it.resultCode

        val data = it.data

        val transaction: Transaction? =
            data?.getParcelableExtra(CheckoutActivity.CHECKOUT_RESULT_TRANSACTION)
        val resourcePath = data?.getStringExtra(CheckoutActivity.CHECKOUT_RESULT_RESOURCE_PATH)
        val error: PaymentError? = data?.getParcelableExtra(CheckoutActivity.CHECKOUT_RESULT_ERROR)


        if (resourcePath.isNullOrEmpty()) {
            onErrorCallback.invoke(null)
            return
        }

        when (resultCode) {
            CheckoutActivity.RESULT_OK -> {
                /* transaction completed */

                /* resource path if needed */
                if (transaction?.transactionType === TransactionType.SYNC) {
                    /* check the result of synchronous transaction */
                    onSuccessCallbacks.invoke(resourcePath)
                }
            }
            CheckoutActivity.RESULT_CANCELED -> {
                this.onCancelCallbacks.invoke(resourcePath)
            }

            CheckoutActivity.RESULT_ERROR -> {
                onErrorCallback.invoke(null)
                Timber.e(error?.errorMessage)
            }

        }
    }

    open fun onSdkResultNewIntent(intent: Intent?) {

        val checkoutId = intent?.data?.getQueryParameter("id")
        val resourcePath = intent?.data?.getQueryParameter("resourcePath")

        Timber.e("checkoutId $checkoutId")
        Timber.e("resourcePath $resourcePath")

        if (resourcePath.isNullOrEmpty()) {
            onErrorCallback.invoke(null)
            return
        }

        onSuccessCallbacks.invoke(resourcePath)

    }


    private fun initConstructorParams(
        context: Context?,
        schema: String?,
        onErrorCallback: (String?) -> Unit,
        onSuccessCallbacks: (resourcePath: String) -> Unit,
        onCancelCallbacks: (resourcePath: String) -> Unit
    ) {

        this.context = context
        this.schema = schema
        this.onErrorCallback = onErrorCallback
        this.onSuccessCallbacks = onSuccessCallbacks
        this.onCancelCallbacks = onCancelCallbacks
    }

    open fun startSdk(checkoutId: String?, brand: HyperPayMethodType = HyperPayMethodType.DEFAULT) {

        val context = context ?: return

        if (checkoutId.isNullOrEmpty()) {
            onErrorCallback?.invoke(null)
            return
        }

        val paymentBrands: MutableSet<String> = LinkedHashSet()

        when (brand) {
            HyperPayMethodType.VisaMaster -> {
                paymentBrands.add("VISA")
                paymentBrands.add("MASTER")
            }
            HyperPayMethodType.Mada -> {
                paymentBrands.add("MADA")
            }
            HyperPayMethodType.DEFAULT -> {
                paymentBrands.add("VISA")
                paymentBrands.add("MASTER")
                paymentBrands.add("MADA")

            }
        }

        val checkoutSettings = CheckoutSettings(
            checkoutId,
            paymentBrands,
            if (App.appInstance?.getFlavorType() != FlavorType.PROD.value) Connect.ProviderMode.TEST else Connect.ProviderMode.LIVE
        )
        checkoutSettings.isTotalAmountRequired = true
        checkoutSettings.skipCVVMode = CheckoutSkipCVVMode.NEVER
        checkoutSettings.cardBrandsDisplayMode = CheckoutCardBrandsDisplayMode.SEPARATE
        checkoutSettings.storePaymentDetailsMode = CheckoutStorePaymentDetailsMode.PROMPT
        checkoutSettings.shopperResultUrl = "${schema}://result"
        checkoutSettings.locale = Locale.getDefault().language

        // Set shopper result URL
        val intent = checkoutSettings.createCheckoutActivityIntent(context)

        activityResultLauncher?.launch(intent)
    }

}