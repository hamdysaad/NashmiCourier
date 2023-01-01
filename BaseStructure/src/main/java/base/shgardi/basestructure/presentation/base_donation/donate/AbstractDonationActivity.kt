package base.shgardi.basestructure.presentation.base_donation.donate

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.viewModels
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.fragment.findNavController
import base.shgardi.basestructure.R
import base.shgardi.basestructure.base.BaseActivity
import base.shgardi.basestructure.databinding.ActivityDonationBinding
import base.shgardi.basestructure.online_payment.OnlinePaymnetVM
import base.shgardi.basestructure.online_payment.TransactionPaymnetV2
import timber.log.Timber

abstract class AbstractDonationActivity : BaseActivity<ActivityDonationBinding>() {

    protected abstract val schema: String
    private lateinit var nav: NavController
    private var transactionPayment: TransactionPaymnetV2? = null
    private val onlinePaymentVM: OnlinePaymnetVM by viewModels()
    private var partnerName: String? = null

    override val layoutRes: Int
        get() = R.layout.activity_donation

    @SuppressLint("UseCompatLoadingForDrawables")
    override fun initUI(savedInstanceState: Bundle?) {
        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.fragment_host_container) as NavHostFragment
        nav = navHostFragment.findNavController()
        nav.setGraph(R.navigation.nav_donation, intent.extras)
        initTransAction()
    }

    override fun onSupportNavigateUp(): Boolean {
        return if (nav.navigateUp())
            nav.navigateUp() || super.onSupportNavigateUp()
        else {
            finish()
            false
        }
    }


    fun openTransaction(checkoutId: String, name: String?) {
        partnerName = name
        transactionPayment?.startTransactionWithCheckout(checkoutId,"")
    }


    private fun initTransAction() {
        transactionPayment = TransactionPaymnetV2(
            activity = this,
            onlinePaymnetVM = onlinePaymentVM,
            schema = schema,
            onErrorCallback = { onPaymentError() },
            onSuccessCallbacks = { showDonationSuccess() },
            onCancelCallback = {},
            onWalletCancelCallback = {}
        )
    }


    private fun onPaymentError() {
        showErrorMsgDialog(getString(R.string.paymentError))
    }


    private fun showDonationSuccess() {
        nav.navigate(
            DonationFragmentDirections.actionDonationFragmentToDonateSuccessDialog(
                partnerName ?: ""
            )
        )
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        if (intent?.scheme.equals(schema)) {
            if (intent != null) {
                transactionPayment?.onSdkResultNewIntent(intent)
            }
        } else
            showErrorMsgDialog(getString(R.string.paymentError))

    }

    abstract fun navigateToChargeWallet(chargeWalletResult: ActivityResultLauncher<Intent>?)

    companion object {

        fun <T : AbstractDonationActivity> startDonationActivity(
            context: Context?,
            donate: Bundle,
            clazz: Class<T>
        ) {
            context?.startActivity(Intent(context, clazz).apply {
                putExtras(donate)
            })
        }

    }

}