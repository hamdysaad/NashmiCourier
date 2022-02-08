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
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils.extractDateToNewFormat
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils.toTimeOnly
import org.koin.androidx.viewmodel.ext.android.viewModel

class CourierRewardsFragment : BaseFragment() {

    private lateinit var rewardBinding : FragmentCourierRewardBinding
    private  var rewardsAdapter : CourierRewardAdapter?= null

    private val rewardViewModel : RewardViewModel by viewModel()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        rewardBinding = FragmentCourierRewardBinding.inflate(inflater)
        rewardsAdapter = CourierRewardAdapter(requireContext())
        rewardBinding.rvRewards.adapter = rewardsAdapter

        rewardViewModel.getRewardsList()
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
                    it.data?.let { it1 -> rewardsAdapter?.updateData(it1) }
                }

                Status.ERROR->{
                    hideDialogLoading()
                }

                Status.LOADING->showDialogLoading()
            }
        })
    }


}