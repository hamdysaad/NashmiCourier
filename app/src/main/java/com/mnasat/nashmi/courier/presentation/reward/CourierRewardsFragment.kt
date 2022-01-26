package com.mnasat.nashmi.courier.presentation.reward

import android.animation.ObjectAnimator
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.mnasat.nashmi.courier.databinding.FragmentCourierRewardBinding
import com.mnasat.nashmi.courier.presentation.base.BaseFragment

class CourierRewardsFragment : BaseFragment() {

    private lateinit var rewardBinding : FragmentCourierRewardBinding
    private  var rewardsAdapter : CourierRewardAdapter?= null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        rewardBinding = FragmentCourierRewardBinding.inflate(inflater)
        rewardsAdapter = CourierRewardAdapter(requireContext())
        rewardBinding.rvRewards.adapter = rewardsAdapter

       // RewardCompleteDialog.showDialog(requireContext())
       // RewardFoundDialog.showDialog(requireContext())

        return rewardBinding.root
    }
}