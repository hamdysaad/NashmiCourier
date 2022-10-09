package com.mnasat.nashmi.courier.presentation.finance.loyalty


import android.os.Bundle
import androidx.lifecycle.lifecycleScope
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.utils.navigateSafe
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentMyPointsBinding
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseAFragment
import com.mnasat.nashmi.courier.presentation.finance.loyalty.listeners.MyPointsListeners
import com.mnasat.nashmi.courier.presentation.finance.loyalty.view_models.MyPointsViewModel
import org.koin.androidx.viewmodel.ext.android.sharedViewModel

class MyPointsFragment : CourierAppBaseAFragment<FragmentMyPointsBinding>(), MyPointsListeners {

    private val viewModel by sharedViewModel<MyPointsViewModel>()

    override val layoutRes: Int
        get() = R.layout.fragment_my_points

    override fun initUI(savedInstanceState: Bundle?) {
        binding.eventListener = this
        viewModel.getMyPoints()
        setUpObserves()
    }

    private fun setUpObserves() {
        lifecycleScope.launchWhenResumed {
            viewModel.myPointsFlowState.collect {
                when (it.status) {
                    Status.LOADING -> showDialogLoading()
                    Status.SUCCESS -> {
                        hideDialogLoading()
//                        updateViews(it.data?.totalBalance, it.data?.totalValue)
                    }
                    Status.ERROR -> {
                        hideDialogLoading()
                        showErrorMsgDialog(it.message)
                    }
                }
            }
        }
    }

    override fun openPointsHistory() {
        navigateSafe(MyPointsFragmentDirections.actionMyPointsFragmentToPointsHistoryFragment("850"))
    }

    override fun openRedeemPoints() {
        navigateSafe(MyPointsFragmentDirections.actionMyPointsFragmentToRedeemPointsFragment("10"))
    }

    override fun openBadges() {
        navigateSafe(MyPointsFragmentDirections.actionMyPointsFragmentToBadgesFragment())
    }


}
