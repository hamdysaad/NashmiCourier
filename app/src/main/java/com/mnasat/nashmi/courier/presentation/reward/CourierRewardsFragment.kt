package com.mnasat.nashmi.courier.presentation.reward

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import base.shgardi.basestructure.data_layer.Status
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentCourierRewardBinding
import com.mnasat.nashmi.courier.domain.models.responses.CourierRewardItem
import com.mnasat.nashmi.courier.presentation.base.BaseFragment
import org.koin.androidx.viewmodel.ext.android.viewModel

class CourierRewardsFragment : BaseFragment() {

    private lateinit var rewardBinding : FragmentCourierRewardBinding
    private  var rewardsAdapter : CourierRewardAdapter?= null

    private val rewardViewModel : RewardViewModel by viewModel<RewardViewModel>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        rewardBinding = FragmentCourierRewardBinding.inflate(inflater)
        rewardsAdapter = CourierRewardAdapter(requireContext())
        rewardBinding.rvRewards.adapter = rewardsAdapter

        observeOnData()
       // RewardCompleteDialog.showDialog(requireContext())
       // RewardFoundDialog.showDialog(requireContext())

        return rewardBinding.root
    }

    private fun observeOnData() {
        rewardViewModel.rewardsListLiveData.observe(viewLifecycleOwner,{
            when(it.status){
                Status.SUCCESS->{
                    hideDialogLoading()
                    setUpUiLogic(it.data)
                }

                Status.ERROR->{
                    hideDialogLoading()
                }

                Status.LOADING->showDialogLoading()
            }
        })
    }

    private fun setUpUiLogic(data: List<CourierRewardItem>?) {
        data?.map {
            it.backGroundColor = if (it.status == RewardStatues.EXPIRED.value ) R.color.dim_gray_2 else R.color.white_smoke2
        }
    }
}