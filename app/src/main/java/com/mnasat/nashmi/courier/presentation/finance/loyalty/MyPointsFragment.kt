package com.mnasat.nashmi.courier.presentation.finance.loyalty


import android.os.Bundle
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.shgardi.network.Status
import com.shgardi.basecore.presentation.extensions.navigateSafe
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentMyPointsBinding
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.my_points.LoyaltyPointsModel
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseAFragment
import com.mnasat.nashmi.courier.presentation.finance.loyalty.listeners.MyPointsListeners
import com.mnasat.nashmi.courier.presentation.finance.loyalty.view_models.MyPointsViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MyPointsFragment : CourierAppBaseAFragment<FragmentMyPointsBinding>(), MyPointsListeners {

    private val viewModel: MyPointsViewModel by activityViewModels()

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
                        updateUiState(it.data)
                    }
                    Status.ERROR -> {
                        hideDialogLoading()
                        updateUiState(
                            LoyaltyPointsModel(
                                totalBalance = 0,
                                deliveryRate = 30
                            )
                        )
                        showErrorMsgDialog(it.message)
                    }
                    else -> {}
                }
            }
        }
    }

    private fun updateUiState(loyaltyPointsModel: LoyaltyPointsModel?) {
        viewModel.loyaltyPointsModel = loyaltyPointsModel ?: LoyaltyPointsModel()
        binding.myPointsUiState = viewModel.loyaltyPointsModel

    }

    override fun openPointsHistory() {
        navigateSafe(
            MyPointsFragmentDirections.actionMyPointsFragmentToPointsHistoryFragment(
                viewModel.loyaltyPointsModel.totalBalance.toString()
            )
        )
    }

    override fun openRedeemPoints() {
        navigateSafe(
            MyPointsFragmentDirections.actionMyPointsFragmentToRedeemOptions(
                viewModel.loyaltyPointsModel.totalBalance.toString()
            )
        )
    }

    override fun openFaq() {
        navigateSafe(
            MyPointsFragmentDirections.actionMyPointsFragmentToFaq()
        )
    }

    override fun openBadges() {
        navigateSafe(MyPointsFragmentDirections.actionMyPointsFragmentToBadgesFragment())
    }


}
