package base.shgardi.basestructure.online_payment

import android.content.Context
import android.content.Intent
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.Observer
import androidx.lifecycle.observe
import base.shgardi.basestructure.base.BaseActivity
import base.shgardi.basestructure.base.BaseFragment
import base.shgardi.basestructure.data_layer.Status

@Deprecated("use TransactionPaymnetV2")
open class TransactionPaymnet {


    private var configeCheckoutSetting: ConfigCheckoutSettingV2? = null

    private lateinit var onSuccessCallbacks: (String?) -> Unit
    private var hideDialogLoadingCallback: () -> Unit
    private var showDialogLoadingCallback: () -> Unit
    private var lifecycleOwner: LifecycleOwner? = null
    var vm: OnlinePaymnetVM? = null
    var checkoutId: String? = null
    var context: Context? = null
    var schema: String? = null
    var onErrorCallback: ((String?) -> Unit)? = null


    constructor(
        activity: BaseActivity<*>,
        onlinePaymnetVM: OnlinePaymnetVM?,
        schema: String?,
        onErrorCallback: (String?) -> Unit,
        onSuccessCallbacks: (String?) -> Unit
    ) {

        hideDialogLoadingCallback = { activity.hideDialogLoading() }
        showDialogLoadingCallback = { activity.showDialogLoading() }

        configeCheckoutSetting = ConfigCheckoutSettingV2(
            activity = activity,
            schema = schema,
            onErrorCallback = onErrorCallback,
            onSuccessCallbacks = {
                onTransactionSdkSuccess(it)
            },
            onCancelCallbacks = {}
        )

        initConstructorParams(
            onlinePaymnetVM,
            activity,
            activity,
            schema,
            onErrorCallback,
            onSuccessCallbacks
        )
    }


    constructor(

        fragment: BaseFragment<*>,
        onlinePaymnetVM: OnlinePaymnetVM?,
        schema: String?,
        onErrorCallback: (String?) -> Unit,
        onSuccessCallbacks: (String?) -> Unit
    ) {

        hideDialogLoadingCallback = { fragment.hideDialogLoading() }

        showDialogLoadingCallback = { fragment.showDialogLoading() }

        configeCheckoutSetting = ConfigCheckoutSettingV2(
            fragment = fragment,
            schema = schema,
            onErrorCallback = onErrorCallback,
            onSuccessCallbacks = {
                onTransactionSdkSuccess(it)
            },
            onCancelCallbacks = {}
        )

        initConstructorParams(
            onlinePaymnetVM,
            fragment.viewLifecycleOwner,
            fragment.context,
            schema,
            onErrorCallback,
            onSuccessCallbacks
        )
    }

    open fun onTransactionSdkSuccess(resourcePath: String) {


        if (checkoutId.isNullOrEmpty()) {

            onErrorCallback?.invoke(null)

            return
        }

        lifecycleOwner?.let {
            vm?.checkPaymentChargeResult(resourcePath, checkoutId!!)?.observe(it) {

                hideDialogLoading()

                when (it.status) {

                    Status.LOADING -> showDialogLoading()

                    Status.SUCCESS -> {
                        onSuccessCallbacks.invoke(it.data?.response?.paymentMessage)
                    }

                    else -> {
                        onErrorCallback?.invoke(it.message)
                    }

                }
            }
        }
    }

    open fun onSdkResultNewIntent(intent: Intent) {
        configeCheckoutSetting?.onSdkResultNewIntent(intent)
    }

    private fun initConstructorParams(
        vm: OnlinePaymnetVM?,
        lifecycleOwner: LifecycleOwner,
        context: Context?,
        schema: String?,
        onErrorCallback: (String?) -> Unit,
        onSuccessCallbacks: (String?) -> Unit
    ) {

        this.context = context
        this.schema = schema
        this.vm = vm
        this.lifecycleOwner = lifecycleOwner
        this.onErrorCallback = onErrorCallback
        this.onSuccessCallbacks = onSuccessCallbacks
    }

    open fun startTransaction(
        amount: String,
        orderId: String = "",
        paymentBrandSelected: HyperPayMethodType = HyperPayMethodType.VisaMaster
    ) {


        lifecycleOwner?.let {
            vm?.fetchCheckoutId(amount, orderId, paymentBrandSelected)?.observe(it, Observer {

                hideDialogLoading()

                when (it.status) {


                    Status.LOADING -> showDialogLoading()

                    Status.SUCCESS -> {

                        val checkoutId = it.data?.response?.providerCheckoutId

                        this.checkoutId = checkoutId

                        configeCheckoutSetting?.startSdk(checkoutId)

                    }

                    else -> onErrorCallback?.invoke(null)
                }

            })
        }
    }


    private fun hideDialogLoading() {
        hideDialogLoadingCallback.invoke()
    }

    private fun showDialogLoading() {
        showDialogLoadingCallback.invoke()
    }

}