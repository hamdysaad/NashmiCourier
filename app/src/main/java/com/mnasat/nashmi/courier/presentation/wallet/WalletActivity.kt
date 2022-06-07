package com.mnasat.nashmi.courier.presentation.wallet

import android.content.Context
import android.content.Intent
import androidx.lifecycle.Observer
import androidx.navigation.findNavController
import androidx.navigation.fragment.NavHostFragment
import base.shgardi.basestructure.base.authentication.login.UserType
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.utils.ToastUtils
import base.shgardi.basestructure.wallet.AbstractWalletActivity
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.models.responses.ClaimResponse
import com.mnasat.nashmi.courier.presentation.dialog.AvailableServicesDialog
import com.mnasat.nashmi.courier.presentation.home.runningorders.RunningOrderViewModel
import kotlinx.android.synthetic.main.activity_new_invoice.view.*
import org.koin.androidx.viewmodel.ext.android.viewModel
import timber.log.Timber

class WalletActivity : AbstractWalletActivity() {

    private var availableServicesDialog: AvailableServicesDialog? = null
    var ncb: ClaimResponse? = null
    var stc: ClaimResponse? = null
    var numberOfOrders = 0
    private val runningOrderViewModel: RunningOrderViewModel by viewModel()

    private val model by viewModel<CourierWalletViewModel>()

    companion object {
        private const val USER_TYPE = "userType"
        fun startActivity(
            context: Context?
        ) {
            val intent = Intent(context, WalletActivity::class.java)
            intent.putExtra(USER_TYPE, UserType.DRIVER)
            context?.startActivity(intent)
        }
    }

    override val userType: Int
        get() = intent.getIntExtra(USER_TYPE, UserType.DRIVER)

    override fun openWithdraw() {
        showBottomDialogWithdraw()
        //   findNavController().graph.
      val host = supportFragmentManager.findFragmentById(base.shgardi.basestructure.R.id.wallet_host_container) as NavHostFragment

     //   super.binding.walletHostContainer.fragmentContainer
    }

    private fun showBottomDialogWithdraw() {
        availableServicesDialog = AvailableServicesDialog(this)
        if (availableServicesDialog?.dialog?.isShowing == true) return

        doRequest()
    }

    private fun doRequest() {
        Timber.e("doRequest: step1")
        showDialogLoading()

        model.getAvailableClaims().observe(this, Observer {
            hideDialogLoading()
            Timber.e("observeBanksResponse: ")

//            if (walletValue <= 0.0) {
//                doToast(this, getString(R.string.not_enough_balance))
//                return@Observer
//            }
            if (it?.response == null) {
                showNotAvailableDialog()
                return@Observer
            }

            ncb = it.response.firstOrNull { it.name == getString(R.string.NCB) }
            stc = it.response.firstOrNull { it.name == getString(R.string.STC) }
            if (stc?.isAvailable == false && ncb?.isAvailable == false) {
                showNotAvailableDialog()
                return@Observer
            }
            availableServicesDialog?.showDialog(ncb, stc)
        })
    }


    private fun showNotAvailableDialog() {
        ServiceNotAvailableDialog().showDialog(this)
    }

    private fun getRunningOrders() {
        showDialogLoading()
        runningOrderViewModel.getRunningOrders()
    }

    private fun observeRunningOrders() {
        runningOrderViewModel.runningOrdersLiveData.observe(
            this
        ) {
            hideDialogLoading()
            when (it.status) {
                Status.LOADING -> showDialogLoading()
                Status.SUCCESS -> {
                    numberOfOrders = it?.data?.size ?: 0
                }
                else -> ToastUtils.showErrorToast(
                    this,
                    it.message ?: getString(R.string.anErrorOccured)
                )
            }
        }

        runningOrderViewModel.errorMessage.observe(this, Observer {
            hideDialogLoading()
            com.mnasat.nashmi.courier.presentation.utiles.doToast(this, it)
        })
    }


}