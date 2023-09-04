package com.mnasat.nashmi.courier.presentation.reward

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.shgardi.network.Status
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentCourierRewardBinding
import com.mnasat.nashmi.courier.presentation.base.CourierBaseBackFragment
import com.mnasat.nashmi.courier.presentation.models.rewards.CourierRewardItemUiState
import com.mnasat.nashmi.courier.presentation.utiles.showErrorToast
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CourierRewardsFragment : CourierBaseBackFragment<FragmentCourierRewardBinding>() {

    private var rewardsAdapter: CourierRewardAdapter? = null

    private val rewardViewModel: RewardViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        rewardsAdapter = CourierRewardAdapter(requireContext())
        binding.rvRewards.adapter = rewardsAdapter
        rewardViewModel.getRewardsList()
        observeOnData()
       // initViwModel()
    }

//    override fun onDestroy() {
//        super.onDestroy()
//        rewardViewModel.onDestroy()
//    }
//
//    private fun initViwModel() {
//        rewardViewModel.initView()
//    }


    private fun observeOnData() {
        lifecycleScope.launchWhenStarted {
            rewardViewModel.rewardListFlowState.collect {
                when (it.status) {
                    Status.SUCCESS -> {
                        hideDialogLoading()
                        bindData(it.data)
                        binding.swipeRefreshLayout.isRefreshing = false
                    }
                    Status.ERROR -> {
                        hideDialogLoading()
                        binding.swipeRefreshLayout.isRefreshing = false
                        showErrorToast(
                            requireActivity(),
                            it.message ?: getString(R.string.anErrorOccured),
                            Toast.LENGTH_LONG
                        )
                    }

                    Status.LOADING -> showDialogLoading()
                    else -> {}
                }
            }
        }
    }

    private fun bindData(data: List<CourierRewardItemUiState>?) {
        if (data?.isEmpty() == true)
            binding.noRewards.isVisible = true
        else
            data?.let { rewardsAdapter?.differ?.submitList(it) }
    }

    override val title: String?
        get() = context?.getString(R.string.rewards)

    override fun initUI(savedInstanceState: Bundle?) {

        binding.swipeRefreshLayout.setOnRefreshListener {
            rewardViewModel.getRewardsList()
        }

    }

    override val layoutRes: Int
        get() = R.layout.fragment_courier_reward


}