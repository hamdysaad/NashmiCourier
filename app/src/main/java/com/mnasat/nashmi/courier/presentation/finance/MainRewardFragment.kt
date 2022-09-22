package com.mnasat.nashmi.courier.presentation.finance

import android.os.Bundle
import android.view.View
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.MainRewardItemBinding
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseAFragment
import com.mnasat.nashmi.courier.presentation.home.adapters.SegmentRewardAdapter
import com.mnasat.nashmi.courier.presentation.models.rewards.CourierRewardItemUiState
import com.mnasat.nashmi.courier.presentation.reward.RewardCompleteDialog
import com.mnasat.nashmi.courier.presentation.reward.RewardFoundDialog
import com.mnasat.nashmi.courier.presentation.reward.RewardViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.android.synthetic.main.main_reward_item.view.*


@AndroidEntryPoint
class MainRewardFragment : CourierAppBaseAFragment<MainRewardItemBinding>() {

    private val rewardViewModel by activityViewModels<RewardViewModel>()

    override val layoutRes: Int
        get() = R.layout.main_reward_item

    override fun initUI(savedInstanceState: Bundle?) {
        addObservers()
    }

    private fun bindRewardProgress(courierRewardItemUiState: CourierRewardItemUiState) {
        binding.mainContainer.visibility = View.VISIBLE
        binding.rewardUiState = courierRewardItemUiState
        binding.tvTitle.text = courierRewardItemUiState.rewardTitleText?.let { getString(it) }
        val segmentRewardAdapter = SegmentRewardAdapter()
        courierRewardItemUiState.driverRewardSegments?.let { segmentRewardAdapter.updateData(it) }
        val layoutManager = LinearLayoutManager(
            context,
            LinearLayoutManager.HORIZONTAL, false
        )
        binding.mainContainer.rc_segment.layoutManager = layoutManager
        binding.mainContainer.rc_segment.adapter = segmentRewardAdapter
//        // check popup
        if (courierRewardItemUiState.showAchievedRewardPopup == true) {

            RewardCompleteDialog.showDialog(requireContext(), courierRewardItemUiState)
            courierRewardItemUiState.showAchievedRewardPopup = false
        }
        if (courierRewardItemUiState.showNewRewardPopup == true) {
            RewardFoundDialog.showDialog(requireContext(), courierRewardItemUiState)
            courierRewardItemUiState.showNewRewardPopup = false
        }
    }


    private fun addObservers() {
        lifecycleScope.launchWhenStarted {
            rewardViewModel.rewardProgressFlowState.collect {
                if (it.data != null) {
                    bindRewardProgress(it.data!!)
                }
            }
        }

    }

}
