package base.shgardi.basestructure.wallet.charge_wallet


import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.viewModels
import androidx.lifecycle.Observer
import base.shgardi.basestructure.R
import base.shgardi.basestructure.app_base.toolbar.BackToolbarActivity
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.databinding.FragmentChargeWalletBinding
import base.shgardi.basestructure.online_payment.HyperPayMethodType
import base.shgardi.basestructure.online_payment.OnlinePaymnetVM
import base.shgardi.basestructure.online_payment.TransactionPaymnet
import base.shgardi.basestructure.utils.ToastUtils
import base.shgardi.basestructure.wallet.WalletVM
import timber.log.Timber


abstract class AbstractChargeWalletActivity : BackToolbarActivity<FragmentChargeWalletBinding>() {

    abstract val schema: String
    private var transactionPayment: TransactionPaymnet? = null
    private var paymentBrandSelected: HyperPayMethodType = HyperPayMethodType.DEFAULT
    var amountEditTextHandler: AmountEditTextHandler? = null
    var amountRGHandler: AmountRGHandler? = null
    val chargeWalletVM: ChargeWalletVM by viewModels()
    val walletVM: WalletVM by viewModels()
    val onlinePaymnetVM: OnlinePaymnetVM by viewModels()

    override val endIcon: Int?
        get() = R.drawable.icon_ionic_wallet

    override val layoutRes: Int
        get() = R.layout.fragment_charge_wallet

    override fun initUI(savedInstanceState: Bundle?) {

        title = getString(R.string.charge_wallat)

        transactionPayment = TransactionPaymnet(
            activity = this,
            onlinePaymnetVM = onlinePaymnetVM,
            schema = schema,
            onErrorCallback = { onPaymentError() },
            onSuccessCallbacks = { onCheckPaymentResultSuccess(it) }
        )

        binding.chargeWalletVM = chargeWalletVM

        binding.walletVM = walletVM

//        binding?.onSubmitClick = View.OnClickListener {
//            if (binding.paymentMethodCheckLayout.radioButtonVisaMaster.isChecked || binding.paymentMethodCheckLayout.radioButtonMada.isChecked) {
//                onSubmitClick()
//            } else {
//                Toast.makeText(
//                    this,
//                    getString(R.string.please_select_payment_type),
//                    Toast.LENGTH_SHORT
//                ).show()
//                YoYo.with(Techniques.Shake).duration(500)
//                    .playOn(binding.paymentMethodCheckLayout.root)
//            }
//        }

        amountRGHandler = AmountRGHandler(this, binding, chargeWalletVM)

        amountEditTextHandler = AmountEditTextHandler(this, binding, chargeWalletVM)

        //update ui
        initPaymentMethodRG()

        /*Observe wallet value*/
        observeWalletValue()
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
        walletVM.onWalletValueRes.observe(this, Observer {

            hideDialogLoading()

            when (it.status) {

                Status.LOADING -> showDialogLoading()

                Status.SUCCESS -> {
                    //Set Wallet value
                }

                else -> showErrorMsgDialog(it.message ?: getString(R.string.anErrorOccured))
            }
        })
    }

    open fun onCheckPaymentResultSuccess(paymentMessage: String?) {

        showDialogLoading()

        Handler(Looper.myLooper()!!).postDelayed({

            walletVM.updateWalletValue()
            paymentMessage?.let {
                ToastUtils.showSuccessToast(
                    this,
                    it
                )

            }
            setResult(RESULT_CODE_SUCCESS)

        }, 5 * 1000L)
    }


    open fun onPaymentError() {
        showPaymentError()
    }

    open fun onSubmitClick() {

        startPaymentTransaction()

        //VAlidation
//        FormValidation().addField(
//            chargeWalletVM.amount, -1, listOf(
//                Required(getString(R.string.amountRequireMsg)),
//                Between(getString(R.string.amountRangeMsg), 50, 1000)
//            )
//        ).validate(object : FormValidationHandler {
//
//            override fun onFailure(fields: ArrayList<FormValidationError?>) {
//                showErrorMsgDialog(fields[0]?.messages?.get(0)?.getMsgString())
//            }
//
//            override fun onSuccess() {
//                startPaymentTransaction()
//            }
//        })
    }

    private fun startPaymentTransaction() {

        if (chargeWalletVM.amount.isNullOrEmpty()) {
            showAmountRequiredErrorMessage()
            return
        }

        transactionPayment?.startTransaction(chargeWalletVM.amount!!)

    }

    private fun showAmountRequiredErrorMessage() {
        showErrorMsgDialog(getString(R.string.amountRequireMsg))
    }

    fun showPaymentError() {
        showErrorMsgDialog(getString(R.string.paymentError))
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
    }
}
