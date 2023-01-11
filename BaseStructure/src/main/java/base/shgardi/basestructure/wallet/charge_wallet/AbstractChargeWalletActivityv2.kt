package base.shgardi.basestructure.wallet.charge_wallet


import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import base.shgardi.basestructure.R
import base.shgardi.basestructure.app_base.toolbar.BackToolbarActivity
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.databinding.FragmentChargeWalletV2Binding
import base.shgardi.basestructure.online_payment.HyperPayMethodType
import base.shgardi.basestructure.online_payment.OnlinePaymnetVM
import base.shgardi.basestructure.online_payment.TransactionPaymnetV2
import base.shgardi.basestructure.utils.ToastUtils
import base.shgardi.basestructure.wallet.WalletViewModel
import com.daimajia.androidanimations.library.YoYo
import timber.log.Timber


abstract class AbstractChargeWalletActivityv2 : BackToolbarActivity<FragmentChargeWalletV2Binding>() {

    abstract val schema: String
    private var transactionPayment: TransactionPaymnetV2? = null
    private var paymentBrandSelected: HyperPayMethodType = HyperPayMethodType.DEFAULT
    var amountEditTextHandler: AmountEditTextHandlerV2? = null
    var amountRGHandler: AmountRGHandlerV2? = null
    val walletViewModel: WalletViewModel by viewModels()
    val onlinePaymnetVM: OnlinePaymnetVM by viewModels()

    override val endIcon: Int?
        get() = R.drawable.icon_ionic_wallet

    override val layoutRes: Int
        get() = R.layout.fragment_charge_wallet_v2

    override fun initUI(savedInstanceState: Bundle?) {

        toolBarTitle = getString(R.string.charge_wallat)

        transactionPayment = TransactionPaymnetV2(
            activity = this,
            onlinePaymnetVM = onlinePaymnetVM,
            schema = schema,
            onErrorCallback = { onPaymentError() },
            onSuccessCallbacks = { onCheckPaymentResultSuccess(it) },
            onCancelCallback = {onPaymentCancel()},
            onWalletCancelCallback = {}
        )

      //  binding?.chargeWalletVM = chargeWalletVM

//        binding?.walletVM = walletViewModel
//
//        binding?.onSubmitClick = View.OnClickListener {
//            if ( binding.paymentMethodCheckLayout.radioButtonVisaMaster.isChecked ||  binding.paymentMethodCheckLayout.radioButtonMada.isChecked) {
//                onSubmitClick()
//            } else {
//                Toast.makeText(
//                    this,
//                    getString(R.string.please_select_payment_type),
//                    Toast.LENGTH_SHORT
//                ).show()
//                YoYo.with(Techniques.Shake).duration(500).playOn(binding.paymentMethodCheckLayout.root)
//            }
//        }

        amountRGHandler = AmountRGHandlerV2(this, binding, walletViewModel)

        amountEditTextHandler = AmountEditTextHandlerV2(this, binding, walletViewModel )

        //update ui
        initPaymentMethodRG()

        /*Observe wallet value*/
        observeWalletValue()
    }

    open fun onPaymentCancel() {
        showPaymentCancelError()
    }

    open fun initPaymentMethodRG() {

//        binding?.onTypeVisaOrMasterCardBtnClick = View.OnClickListener {
//            paymentBrandSelected = HyperPayMethodType.VisaMaster
//            binding.paymentMethodCheckLayout.radioButtonVisaMaster.isChecked = true
//            binding.paymentMethodCheckLayout.radioButtonMada.isChecked = false
//        }
//        binding?.onTypeMadaBtnClick = View.OnClickListener {
//            paymentBrandSelected = HyperPayMethodType.Mada
//            binding.paymentMethodCheckLayout.radioButtonVisaMaster.isChecked = false
//            binding.paymentMethodCheckLayout.radioButtonMada.isChecked = true
//        }
    }

    open fun observeWalletValue() {
        lifecycleScope.launchWhenStarted {
            walletViewModel.amountFlowState.collect {
                when (it.status) {
                    Status.SUCCESS -> {
                        hideDialogLoading()
                        binding?.tvWalletValueWalletMain?.text = it.data
                    }
                    Status.ERROR -> {
                        hideDialogLoading()
                    }
                    Status.LOADING -> showDialogLoading()
                    else -> {}
                }
            }
        }

        lifecycleScope.launchWhenResumed {
            walletViewModel.providerCheckoutFlowState.collect {
                when (it.status) {
                    Status.SUCCESS -> {
                        hideDialogLoading()
                        if (it.data?.first.isNullOrEmpty()) {
                            showPaymentError()
                            return@collect
                        }
                        transactionPayment?.startTransactionWithCheckout(it.data?.first!!,it.data.second?:"")
                    }
                    Status.ERROR -> {
                        hideDialogLoading()
                    }
                    Status.LOADING -> showDialogLoading()
                    else -> {}
                }
            }
        }

    }

    open fun onCheckPaymentResultSuccess(paymentMessage: String?) {

        showDialogLoading()

        Handler(Looper.myLooper()!!).postDelayed({

            walletViewModel.updateWalletValue()
            paymentMessage?.let {
                ToastUtils.showSuccessToast(
                    this,
                    it
                )

            }
            setResult(RESULT_CODE_SUCCESS)

        }, 5 * 1000)
    }


    open fun onPaymentError() {
        showPaymentError()
    }

    open fun onSubmitClick() {

        startPaymentTransaction()
    }

    private fun startPaymentTransaction() {

        if (walletViewModel.requiredChargedAmount<=0f) {
            showAmountRequiredErrorMessage()
            return
        }

        walletViewModel.getProviderIdForChargeWallet(paymentBrandSelected.value)

       // transactionPayment?.startTransaction(chargeWalletVM.amount!!)

    }

    private fun showAmountRequiredErrorMessage() {
        showErrorMsgDialog(getString(R.string.amountRequireMsg))
    }

    fun showPaymentError() {
        showErrorMsgDialog(getString(R.string.paymentError))
    }

    fun showPaymentCancelError() {
        showErrorMsgDialog(getString(R.string.paymentcancelError))
    }


    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)

        onNewIntentChargeWallet(intent)

    }

    open fun onNewIntentChargeWallet(intent: Intent) {
        Timber.e("onNewIntentChargeWallet")
        if (intent.scheme.equals(schema)) {
            transactionPayment?.onSdkResultNewIntent(intent)
        } else
            showErrorMsgDialog(getString(R.string.paymentError))
    }


    companion object {
        val RESULT_CODE_SUCCESS: Int = 33

        fun startActivityForResult(context: Context?, startForResult: ActivityResultLauncher<Intent>?) {
            startForResult?.launch(Intent(context, AbstractChargeWalletActivityv2::class.java))
        }
    }
}
