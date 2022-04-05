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


    private fun updateAdapter() {
        Timber.e("updateAdapter")

        try {
            val isObservePremium = isObservePremium ?: return
            val isObserveReward = isObserveReward ?: return
            fragmentTypes.clear()
            val fragments = childFragmentManager.fragments
            val bt = childFragmentManager.beginTransaction()
            Timber.e("fragments : $fragments")
            fragments.forEach {
                val f = childFragmentManager.findFragmentByTag(it.javaClass.simpleName)
                f?.let { it1 -> bt.remove(it1) }
                bt.commitNow()
            }
            if (isObservePremium)
                fragmentTypes.add(ProgressContainerEnum.PREMIUM.type)

            if (isObserveReward)
                fragmentTypes.add(ProgressContainerEnum.REWARD.type)

            fragmentTypes.sortBy { it }
            val distinctFragments = fragmentTypes.distinct() // make sure add unique types

            Timber.e("updateAdapter setItems")

            progressAdapter?.setItems(distinctFragments)
            binding.rvProgress.adapter = progressAdapter
        } catch (ex: Exception) {
            ex.printStackTrace()
        }

    }
}