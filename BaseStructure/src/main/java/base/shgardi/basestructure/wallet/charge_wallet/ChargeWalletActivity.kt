package base.shgardi.basestructure.wallet.charge_wallet


import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import base.shgardi.basestructure.App
import base.shgardi.basestructure.R
import base.shgardi.basestructure.app_base.toolbar.BackToolbarActivity
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.databinding.ActivityChargeWalletBinding
import base.shgardi.basestructure.online_payment.HyperPayMethodType
import base.shgardi.basestructure.online_payment.OnlinePaymnetVM
import base.shgardi.basestructure.online_payment.TransactionPaymnetV2
import base.shgardi.basestructure.wallet.ChargeWalletByCodeSuccessDialog
import base.shgardi.basestructure.wallet.WalletViewModel
import base.shgardi.basestructure.wallet.charge_wallet.adapters.ChargeAmountAdapter
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ChargeWalletActivity : BackToolbarActivity<ActivityChargeWalletBinding>(),
    ChargeWalletListener {

    private var transactionPayment: TransactionPaymnetV2? = null
    val walletViewModel: WalletViewModel by viewModels()
    val onlinePaymnetVM: OnlinePaymnetVM by viewModels()

    private val chargeAmountAdapter = ChargeAmountAdapter(this)

    override val layoutRes: Int
        get() = R.layout.activity_charge_wallet

    override val titleBold: Boolean
        get() = true

    override fun initUI(savedInstanceState: Bundle?) {

        toolBarTitle = getString(R.string.charge_wallat)
        walletViewModel.getChargeWalletConfig()

        transactionPayment = TransactionPaymnetV2(
            activity = this,
            onlinePaymnetVM = onlinePaymnetVM,
            schema = getSchema(),
            onErrorCallback = { onPaymentError() },
            onSuccessCallbacks = { onCheckPaymentResultSuccess(it) },
            onCancelCallback = { onPaymentCancel() },
            onWalletCancelCallback = {}
        )

        binding.onSubmitClick = View.OnClickListener {
            if (binding.chargeWalletUiState?.requiredValueToCharged == 0f) {
                showAmountRequiredErrorMessage()
                return@OnClickListener
            }
            if (binding.chargeWalletUiState?.checkValidation() == true) {
                onSubmitClick()
            } else {
                if (binding.chargeWalletUiState?.hyperPayMethodType == HyperPayMethodType.DEFAULT.value) {
                    showErrorMsgDialog(
                        getString(R.string.please_select_payment_type)
                    )
                    YoYo.with(Techniques.Shake).duration(500)
                        .playOn(binding.paymentMethodCheckLayout.root)
                } else
                    showErrorMsgDialog(
                        String.format(
                            getString(R.string.avail_amount_charge),
                            binding.chargeWalletUiState?.minAmountToCharge,
                            binding.chargeWalletUiState?.maxAmountToCharge
                        )
                    )

            }
        }

        //update ui
        initPaymentMethodRG()

        /*Observe wallet value*/
        observeWalletValue()

    }

    private fun getSchema(): String? = (applicationContext as App).getChargeWalletSchema()

    private fun onPaymentCancel() {
        //showPaymentCancelError()
    }

    private fun initPaymentMethodRG() {

        binding.onTypeVisaCardBtnClick = View.OnClickListener {
            // paymentBrandSelected = HyperPayMethodType.VisaMaster
            binding.paymentMethodCheckLayout.radioButtonVisa.isChecked = true
            binding.paymentMethodCheckLayout.radioButtonMaster.isChecked = false
            binding.paymentMethodCheckLayout.radioButtonMada.isChecked = false
            binding.chargeWalletUiState?.hyperPayMethodType = HyperPayMethodType.VisaMaster.value
        }

        binding.onTypeMasterCardBtnClick = View.OnClickListener {
            // paymentBrandSelected = HyperPayMethodType.VisaMaster
            binding.paymentMethodCheckLayout.radioButtonVisa.isChecked = false
            binding.paymentMethodCheckLayout.radioButtonMaster.isChecked = true
            binding.paymentMethodCheckLayout.radioButtonMada.isChecked = false
            binding.chargeWalletUiState?.hyperPayMethodType = HyperPayMethodType.VisaMaster.value
        }

        binding.onTypeMadaBtnClick = View.OnClickListener {
            //  paymentBrandSelected = HyperPayMethodType.Mada
            binding.paymentMethodCheckLayout.radioButtonVisa.isChecked = false
            binding.paymentMethodCheckLayout.radioButtonMaster.isChecked = false
            binding.paymentMethodCheckLayout.radioButtonMada.isChecked = true
            binding.chargeWalletUiState?.hyperPayMethodType = HyperPayMethodType.Mada.value
        }


    }

    private fun observeWalletValue() {

        lifecycleScope.launchWhenStarted {
            walletViewModel.amountFlowState.collect {
                when (it.status) {
                    Status.SUCCESS -> {
                        hideDialogLoading()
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
                        transactionPayment?.startTransactionWithCheckout(
                            it.data?.first!!,
                            it.data.second ?: ""
                        )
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
            walletViewModel.chargeWalletUiStateFlowState.collect {
                binding.chargeWalletUiState = it.data
                if (it.data?.minAmountToCharge != null && it.data.minAmountToCharge > 0)
                    updateAdapter(it.data.minAmountToCharge, it.data.maxAmountToCharge)
            }
        }
    }

    private fun updateAdapter(minAmountToCharge: Float?, maxAmountToCharge: Float?) {
        //  var currentValue: Int = minAmountToCharge.toInt()
        var amountList: MutableList<Int> = mutableListOf(25, 50, 100, 150, 250, 500)
        if ((minAmountToCharge ?: 0f) > 0f && (maxAmountToCharge ?: 0f) > 0f)
            amountList =
                amountList.filter {
                    it >= (minAmountToCharge ?: 0f) && it <= (maxAmountToCharge ?: 0f)
                }
                    .toMutableList()

        if (amountList.size <= 0)
            binding.selectAmount.visibility = View.GONE
        chargeAmountAdapter.differ.submitList(amountList)
        val layoutManager = binding.rcAmounts.layoutManager as GridLayoutManager
        layoutManager.spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
            override fun getSpanSize(position: Int): Int {
                return if (chargeAmountAdapter.itemCount % 3 == 2 && chargeAmountAdapter.itemCount - 1 == position) {
                    2
                } else if (chargeAmountAdapter.itemCount % 3 == 1 && chargeAmountAdapter.itemCount - 1 == position) {
                    3
                } else {
                    1
                }
            }
        }
        binding.rcAmounts.layoutManager = layoutManager
        binding.rcAmounts.adapter = chargeAmountAdapter
        binding.chargeWalletUiState?.listener = this@ChargeWalletActivity
        binding.chargeWalletUiState?.updateRequiredValue(0F, this)

    }

    private fun onCheckPaymentResultSuccess(paymentMessage: String?) {
        showDialogLoading()
        Handler(Looper.myLooper()!!).postDelayed({
            walletViewModel.updateWalletValue()
            paymentMessage?.let {
                ChargeWalletByCodeSuccessDialog().showDialog(
                    this, binding.chargeWalletUiState?.requiredValueToCharged
                ) { finish() }
            }
            setResult(RESULT_CODE_SUCCESS)
        }, 5 * 1000)
    }


    private fun onPaymentError() {
        showPaymentError()
    }

    fun onSubmitClick() {

        startPaymentTransaction()
    }

    private fun startPaymentTransaction() {

        if ((binding.chargeWalletUiState?.requiredValueToCharged ?: 0f) <= 0f) {
            showAmountRequiredErrorMessage()
            return
        }
        walletViewModel.getProviderIdForChargeWallet(
            binding.chargeWalletUiState?.hyperPayMethodType!!,
            binding.chargeWalletUiState?.requiredValueToCharged
        )
    }

    private fun showAmountRequiredErrorMessage() {
        showErrorMsgDialog(getString(R.string.amountRequireMsg))
    }

    private fun showPaymentError() {
        showErrorMsgDialog(getString(R.string.paymentError))
    }

    private fun showPaymentCancelError() {

        showErrorMsgDialog(getString(R.string.paymentcancelError))
    }


    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        onNewIntentChargeWallet(intent)

    }

    private fun onNewIntentChargeWallet(intent: Intent) {
        val schema = getSchema()
        if (intent.scheme.equals(schema)) {
            transactionPayment?.onSdkResultNewIntent(intent)
        } else
            showErrorMsgDialog(getString(R.string.paymentError))
    }

    companion object {
        const val RESULT_CODE_SUCCESS: Int = 33

        fun startActivityForResult(
            context: Context?,
            startForResult: ActivityResultLauncher<Intent>?
        ) {
            context ?: return
            startForResult?.launch(Intent(context, ChargeWalletActivity::class.java))
        }
    }

    override fun clearRBFocus(amount: Float) {
        if (amount != 0F) {
            chargeAmountAdapter.clearCheck()
        }
        binding.chargeWalletUiState?.updateRequiredValue(amount, this)
    }

    override fun clearETFocus() {
        binding.amountET.clearFocus()
        binding.amountET.text = null
    }

    override fun updateSelectValue(amount: Float) {
        clearETFocus()
        binding.chargeWalletUiState?.updateRequiredValue(amount, this)
    }

}
