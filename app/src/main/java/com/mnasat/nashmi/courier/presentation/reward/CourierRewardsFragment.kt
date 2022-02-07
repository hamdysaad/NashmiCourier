package com.mnasat.nashmi.courier.presentation.reward

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import base.shgardi.basestructure.data_layer.Status
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentCourierRewardBinding
import com.mnasat.nashmi.courier.domain.models.responses.CourierRewardItem
import com.mnasat.nashmi.courier.presentation.base.BaseFragment
import com.mnasat.nashmi.courier.presentation.base.CourierBaseBackFragment
import com.mnasat.nashmi.courier.presentation.utiles.showErrorToast
import org.koin.androidx.viewmodel.ext.android.viewModel

class CourierRewardsFragment : CourierBaseBackFragment<FragmentCourierRewardBinding>() {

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
        return rewardBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
      //  rewardBinding = FragmentCourierRewardBinding.inflate(inflater)
        rewardsAdapter = CourierRewardAdapter(requireContext())
        binding.rvRewards.adapter = rewardsAdapter
        rewardViewModel.getRewardsList()
        observeOnData()
    }
    private fun observeOnData() {
        rewardViewModel.rewardsListLiveData.observe(viewLifecycleOwner,{
            when(it.status){
                Status.SUCCESS->{
                    hideDialogLoading()
                    bindData(it.data)
                }

                Status.ERROR->{
                    hideDialogLoading()
                    showErrorToast(requireActivity(),it.message?: getString(R.string.anErrorOccured),Toast.LENGTH_LONG)
                }

                Status.LOADING->showDialogLoading()
            }
        })
    }

    private fun bindData(data: List<CourierRewardItem>?) {
        //if (data?.isEmpty() == true)

        data?.let { rewardsAdapter?.updateData(it) }
        data?.map {
            if (it.showAchievedRewardPopup == true)
             RewardCompleteDialog.showDialog(requireContext(),it)
            if (it.showNewRewardPopup == true)
             RewardFoundDialog.showDialog(requireContext(),it)
        }
    }

    override val title: String?
        get() = context?.getString(R.string.rewards)

    override fun initUI(savedInstanceState: Bundle?) {


    }

    override val layoutRes: Int
        get() = R.layout.fragment_courier_reward


}