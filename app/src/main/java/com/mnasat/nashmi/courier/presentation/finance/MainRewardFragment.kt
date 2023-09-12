package com.mnasat.nashmi.courier.presentation.finance

import android.os.Bundle
import android.view.View
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.Navigation
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.MainRewardItemBinding
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseAFragment
import com.mnasat.nashmi.courier.presentation.home.adapters.SegmentRewardAdapter
import com.mnasat.nashmi.courier.presentation.models.rewards.CourierRewardItemUiState
import com.mnasat.nashmi.courier.presentation.models.rewards.RewardSegmentUiState
import com.mnasat.nashmi.courier.presentation.reward.RewardCompleteDialog
import com.mnasat.nashmi.courier.presentation.reward.RewardFoundDialog
import com.mnasat.nashmi.courier.presentation.reward.RewardViewModel
import com.mnasat.nashmi.courier.presentation.utiles.ClickUtills
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class MainRewardFragment : CourierAppBaseAFragment<MainRewardItemBinding>() {

    private val rewardViewModel by activityViewModels<RewardViewModel>()

    override val layoutRes: Int
        get() = R.layout.main_reward_item

    override fun initUI(savedInstanceState: Bundle?) {
        addObservers()
        openCourierRewards()
        initViwModel()
    }

    override fun onDestroy() {
        super.onDestroy()
        rewardViewModel.onDestroy()
    }

    private fun initViwModel() {
        rewardViewModel.initView()
    }

    private fun openCourierRewards() {
        binding.moreInfo.setOnClickListener {
            ClickUtills.canClick {
                activity?.let { it1 ->
                    Navigation.findNavController(it1, R.id.my_nav_host_fragment)
                        .navigate(R.id.courierRewards, null)
                }
            }
        }
    }

    private fun bindRewardProgress(courierRewardItemUiState: CourierRewardItemUiState) {
        binding.mainContainer.visibility = View.VISIBLE
        binding.rewardUiState = courierRewardItemUiState
        binding.tvTitle.text = courierRewardItemUiState.rewardTitleText?.let { getString(it) }
        val segmentRewardAdapter = SegmentRewardAdapter()
//        var driverRewardSegments: MutableList<RewardSegmentUiState> = mutableListOf()
//        driverRewardSegments.apply {
//            add(RewardSegmentUiState(
//                amount = "20",
//                orderCount = 10,
//                achievedOrderCount = 10,
//                segmentProgress =100,
//
//            ))
//
//            add(RewardSegmentUiState(
//                amount = "25",
//                orderCount = 15,
//                achievedOrderCount = 10,
//                segmentProgress =80,
//
//            ))
//
//            add(RewardSegmentUiState(
//                amount = "30",
//                orderCount = 20,
//                achievedOrderCount = 0,
//                segmentProgress =0,
//
//            ))
//
//            add(RewardSegmentUiState(
//                amount = "35",
//                orderCount = 25,
//                achievedOrderCount = 0,
//                segmentProgress =0,
//
//            ))
//
//            add(RewardSegmentUiState(
//                amount = "40",
//                orderCount = 25,
//                achievedOrderCount = 0,
//                segmentProgress =0,
//
//            ))
//
//            add(RewardSegmentUiState(
//                amount = "45",
//                orderCount = 30,
//                achievedOrderCount = 0,
//                segmentProgress =0,
//
//            ))
//
//        }
        courierRewardItemUiState.driverRewardSegments?.let { segmentRewardAdapter.updateData(it) }
//        driverRewardSegments.let { segmentRewardAdapter.updateData(it) }
        binding.rcSegment.adapter = segmentRewardAdapter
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
