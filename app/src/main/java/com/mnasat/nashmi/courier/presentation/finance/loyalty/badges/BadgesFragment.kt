package com.mnasat.nashmi.courier.presentation.finance.loyalty.badges


import android.os.Bundle
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import base.shgardi.basestructure.data_layer.Status
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentLoyaltyBadgesBinding
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseAFragment
import com.mnasat.nashmi.courier.presentation.finance.loyalty.badges.adapter.BadgesAdapter
import com.mnasat.nashmi.courier.presentation.finance.loyalty.view_models.MyPointsViewModel
import dagger.hilt.android.AndroidEntryPoint
@AndroidEntryPoint
class BadgesFragment : CourierAppBaseAFragment<FragmentLoyaltyBadgesBinding>() {

    private val viewModel: MyPointsViewModel by activityViewModels()
    private val badgesAdapter = BadgesAdapter()
    override val layoutRes: Int
        get() = R.layout.fragment_loyalty_badges

    override fun initUI(savedInstanceState: Bundle?) {
        viewModel.getBadges()
//        badgesAdapter.differ.submitList(
//            listOf(
//                BadgeItemModel(
//                    id = 1,
//                    name = "Bronze",
//                    description = "test asjdasjdgasjhdgasjhdgahsdgasjhdgasjhdgajhsdghasjdgjhasdghajsdghajsdghajsdgajhsdgasjhdgasjhd",
//                    selected = false
//                ),
//                BadgeItemModel(
//                    id = 2,
//                    name = "Silver",
//                    description = "test asjdasjdgasjhdgasjhdgahsdgasjhdgasjhdgajhsdghasjdgjhasdghajsdghajsdghajsdgajhsdgasjhdgasjhd",
//                    selected = true
//                ),
//            )
//        )
//        binding.rcBadges.adapter = badgesAdapter
        setupObserver()
    }

    private fun setupObserver() {
        lifecycleScope.launchWhenResumed {
            viewModel.badgesFlowState.collect {
                when (it.status) {
                    Status.LOADING -> showDialogLoading()
                    Status.SUCCESS -> {
                        hideDialogLoading()
                        badgesAdapter.differ.submitList(it.data)
                        binding.rcBadges.adapter = badgesAdapter
                    }
                    Status.ERROR -> {
                        hideDialogLoading()
                        showErrorMsgDialog(it.message)
                    }
                    else -> {}
                }
            }
        }
    }


}
