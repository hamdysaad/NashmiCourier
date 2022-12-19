package com.mnasat.nashmi.courier.presentation.wallet

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.NavHostFragment
import base.shgardi.basestructure.data.identity.UserType
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.wallet.AbstractWalletActivity
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.models.responses.ClaimResponse
import com.mnasat.nashmi.courier.domain.models.responses.GeneralConfig
import com.mnasat.nashmi.courier.presentation.dialog.AvailableServicesDialog
import com.mnasat.nashmi.courier.presentation.home.runningorders.RunningOrderViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class WalletActivity : AbstractWalletActivity() {

    private var availableServicesDialog: AvailableServicesDialog? = null
    private var ncb: ClaimResponse? = null
    private var stc: ClaimResponse? = null
    private var numberOfOrders = 0
    private val runningOrderViewModel: RunningOrderViewModel by viewModels()
    private val courierWalletViewModel by viewModels<CourierWalletViewModel>()
    override val layoutRes: Int
        get() = R.layout.activity_courier_wallet

    companion object {
        private const val USER_TYPE = "userType"
        fun startActivity(
            context: Context?
        ) {
            val intent = Intent(context, WalletActivity::class.java).apply {
                putExtra(USER_TYPE, UserType.DRIVER.typeId)
            }
            context?.startActivity(intent)
        }
    }

    override val userType: Int
        get() = intent.getIntExtra(USER_TYPE, UserType.DRIVER.typeId)

    override fun openWithdraw() {
        if (GeneralConfig.instance?.orderRunningWithdrawal == false) {
            if (numberOfOrders <= 0)
                showBottomDialogWithdraw()
            else
                showErrorMsgDialog(getString(R.string.you_cant_do_that))
        }
        else
            showBottomDialogWithdraw()

    }

    override fun initUI(savedInstanceState: Bundle?) {
        super.initUI(savedInstanceState)
        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.wallet_host_container) as NavHostFragment
        navController = navHostFragment.navController
        observeRunningOrders()
    }

    override fun openVerifyEmail() {
    }


    private fun showBottomDialogWithdraw() {
        availableServicesDialog = AvailableServicesDialog(this)
        if (availableServicesDialog?.dialog?.isShowing == true) return

        doRequest()
    }


    // todo refactor this request
    private fun doRequest() {
        showDialogLoading()
        courierWalletViewModel.getAvailableClaims().observe(this, Observer {
            hideDialogLoading()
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
        runningOrderViewModel.getRunningOrders()
    }

    private fun observeRunningOrders() {
        runningOrderViewModel.runningOrdersLiveData.observe(
            this
        ) {
            hideDialogLoading()
            when (it.status) {
                Status.SUCCESS -> {
                    numberOfOrders = it?.data?.size ?: 0
                    popWithDrawPage()
                }
                else -> {}
            }
        }

        runningOrderViewModel.errorMessage.observe(this) {
            hideDialogLoading()
            com.mnasat.nashmi.courier.presentation.utiles.doToast(this, it)
        }
    }

    private fun popWithDrawPage() {
        if ((navController.currentDestination?.id == R.id.stcFragment
                    || navController.currentDestination?.id == R.id.confirmTransactionFragment
                    || navController.currentDestination?.id == R.id.selectedAccountFragment)
            && numberOfOrders > 0
        ) {
            navController.popBackStack(R.id.courierWalletFragment, false)
        }
    }

    override fun onResume() {
        super.onResume()
        getRunningOrders()
        checkOnWithdrawDialog()
    }

    private fun checkOnWithdrawDialog() {
        if (availableServicesDialog?.dialog?.isShowing == true)
            availableServicesDialog?.dialog?.dismiss()
    }


}