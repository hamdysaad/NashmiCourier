package com.mnasat.nashmi.courier.presentation.home.progress

import android.os.Bundle
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentProgressContainerBinding
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseAFragment
import com.mnasat.nashmi.courier.presentation.home.adapters.ProgressAdapter
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.RunningShiftSingle
import com.mnasat.nashmi.courier.presentation.reward.RewardViewModel
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.sharedViewModel
import timber.log.Timber


class ProgressContainerFragment :
    CourierAppBaseAFragment<FragmentProgressContainerBinding>() {
    override val layoutRes: Int
        get() = R.layout.fragment_progress_container

    private val rewardViewModel by sharedViewModel<RewardViewModel>()

    var fragmentTypes = mutableListOf<String>()
    var progressAdapter = ProgressAdapter(this, fragmentTypes)


    //make sure all observers observed
    var isObservePremium: Boolean? = null
    var isObserveReward: Boolean? = null

    override fun initUI(savedInstanceState: Bundle?) {
        initProgressAdapter()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Timber.d("ProgressContainerFragment INIt")
    }

    private fun initProgressAdapter() {
        // clean adapter when back again
        fragmentTypes.clear()

        val layoutManager =
            LinearLayoutManager(requireActivity(), LinearLayoutManager.HORIZONTAL, false)
        binding.rvProgress.apply {
            this.layoutManager = layoutManager
            this.adapter = progressAdapter
        }

        RunningShiftSingle.runningShiftLD.observe(this) {
            if (it != null) {
                isObservePremium = true
                fragmentTypes.add(ProgressContainerEnum.PREMIUM.type)
            } else isObservePremium = false
            updateAdapter()
        }

        lifecycleScope.launch() {
            rewardViewModel.rewardProgressFlowState.collect {
                if (it.data != null) {
                    isObserveReward = true
                    fragmentTypes.add(ProgressContainerEnum.REWARD.type)
                } else isObserveReward = false
                updateAdapter()
            }
        }
    }


    fun updateAdapter() {
        isObservePremium ?: return
        isObserveReward ?: return

        //update adapter when other changes happened
        if (!isObservePremium!! && fragmentTypes.contains(ProgressContainerEnum.PREMIUM.type)) {
            for (index in 0 until fragmentTypes.size - 1) {
                if (fragmentTypes[index] == ProgressContainerEnum.PREMIUM.type) fragmentTypes.remove(
                    fragmentTypes[index]
                )
            }
        }

        if (!isObserveReward!! && fragmentTypes.contains(ProgressContainerEnum.REWARD.type)) {
            for (index in 0 until fragmentTypes.size - 1) {
                if (fragmentTypes[index] == ProgressContainerEnum.REWARD.type) fragmentTypes.remove(
                    fragmentTypes[index]
                )
            }
        }

        fragmentTypes.sortBy { it }
        val distinctFragments = fragmentTypes.distinct() // make sure add unique types

        progressAdapter.setItems(distinctFragments)
        binding.rvProgress.adapter = progressAdapter
    }
}