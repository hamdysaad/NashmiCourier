package base.shgardi.basestructure.online_payment

import android.content.Context
import android.content.Intent
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.observe
import base.shgardi.basestructure.base.BaseActivity
import base.shgardi.basestructure.base.BaseFragment
import base.shgardi.basestructure.data_layer.Status

open class TransactionPaymnetV2 {


    private var configeCheckoutSetting: ConfigCheckoutSettingV2? = null

    private lateinit var onSuccessCallbacks: (String?) -> Unit
    private lateinit var onCancelCallbacks: (String?) -> Unit
    private var hideDialogLoadingCallback: () -> Unit
    private var showDialogLoadingCallback: () -> Unit
    private var lifecycleOwner: LifecycleOwner? = null
    var vm: OnlinePaymnetVM? = null
    var providerCheckoutId: String? = null
    var checkoutId: String? = null
    var context: Context? = null
    var schema: String? = null
    var onErrorCallback: ((String?) -> Unit)? = null


    constructor(
        activity: BaseActivity<*>,
        onlinePaymnetVM: OnlinePaymnetVM?,
        schema: String?,
        onErrorCallback: (String?) -> Unit,
        onSuccessCallbacks: (String?) -> Unit,
        onCancelCallback: (String?) -> Unit,
        onWalletCancelCallback: (String?) -> Unit,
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
            onCancelCallbacks = {
                onTransActionCanceled(checkoutId ?: "")
            }
        )

        initConstructorParams(
            onlinePaymnetVM,
            activity,
            activity,
            schema,
            onErrorCallback,
            onSuccessCallbacks,
            onCancelCallback
        )
    }

    constructor(
        fragment: BaseFragment<*>,
        onlinePaymnetVM: OnlinePaymnetVM?,
        schema: String?,
        onErrorCallback: (String?) -> Unit,
        onSuccessCallbacks: (String?) -> Unit,
        onCancelCallback: (String?) -> Unit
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
            onSuccessCallbacks,
            onCancelCallback
        )
    }


    open fun onTransactionSdkSuccess(resourcePath: String) {


        if (providerCheckoutId.isNullOrEmpty()) {

            onErrorCallback?.invoke(null)

            return
        }

        lifecycleOwner?.let {
            vm?.checkPaymentChargeResult(resourcePath, providerCheckoutId!!)?.observe(it) { it ->

                hideDialogLoading()

                when (it.status) {

                    Status.LOADING -> showDialogLoading()

                    Status.SUCCESS -> {
                        if (it.data?.response?.paymentResult == true)
                            onSuccessCallbacks.invoke(it.data.response.paymentMessage)
                        else
                            onErrorCallback?.invoke(it.data?.response?.paymentMessage)

                    }

                    else -> {
                        onErrorCallback?.invoke(it.message)
                    }

                }
            }
        }
    }

    open fun onTransActionCanceled(checkoutId: String) {
        vm?.cancelPayment(checkoutId)
        lifecycleOwner?.lifecycleScope?.launchWhenResumed {
            vm?.cancelPaymentStateFlow?.collect {
                when (it.status) {
                    Status.ERROR -> {
                        hideDialogLoading()
                        onErrorCallback?.invoke(it.message)
                    }
                    Status.SUCCESS -> {
                        hideDialogLoading()
                        onCancelCallbacks.invoke("")

                    }
                    Status.LOADING -> showDialogLoading()
                    else -> {}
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
        onSuccessCallbacks: (String?) -> Unit,
        onCancelCallbacks: (String?) -> Unit
    ) {

        this.context = context
        this.schema = schema
        this.vm = vm
        this.lifecycleOwner = lifecycleOwner
        this.onErrorCallback = onErrorCallback
        this.onSuccessCallbacks = onSuccessCallbacks
        this.onCancelCallbacks = onCancelCallbacks
    }


    open fun startTransactionWithCheckout(providerCheckout: String, checkoutId: String) {
        this.providerCheckoutId = providerCheckout
        this.checkoutId = checkoutId

        lifecycleOwner?.let {
            configeCheckoutSetting?.startSdk(providerCheckoutId)
        }
    }


    private fun hideDialogLoading() {
        hideDialogLoadingCallback.invoke()
    }

    private fun showDialogLoading() {
        showDialogLoadingCallback.invoke()
    }

}