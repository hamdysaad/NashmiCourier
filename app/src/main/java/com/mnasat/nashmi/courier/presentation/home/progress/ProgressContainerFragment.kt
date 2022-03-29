package com.mnasat.nashmi.courier.presentation.home.progress

import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentProgressContainerBinding
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseAFragment
import com.mnasat.nashmi.courier.presentation.finance.MainRewardFragment
import com.mnasat.nashmi.courier.presentation.home.adapters.ProgressAdapter
import com.mnasat.nashmi.courier.presentation.premiumProgram.fragment.PremiumProgressFragment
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

    var fragments = mutableListOf<Fragment>(PremiumProgressFragment(), MainRewardFragment())
    var adapter = ProgressAdapter(this, fragments)
    var firstObservePremium: Boolean? = null
    var firstObserveReward: Boolean? = null

    override fun initUI(savedInstanceState: Bundle?) {
        initProgressAdapter()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Timber.d("ProgressContainerFragment INIt")

    }

    private fun initProgressAdapter() {
        val layoutManager =
            LinearLayoutManager(requireActivity(), LinearLayoutManager.HORIZONTAL, false)
        binding.rvProgress.apply {
            this.layoutManager = layoutManager
            this.adapter = this@ProgressContainerFragment.adapter
        }

//        RunningShiftSingle.runningShiftLD.observe(this) {
//            if (it != null) {
//                firstObservePremium = true
//                fragments.add(PremiumProgressFragment())
//            } else firstObservePremium = false
//            updateAdapter()
//        }
//
//        lifecycleScope.launch() {
//            rewardViewModel.rewardProgressFlowState.collect {
//                if (it.data != null) {
//                    firstObserveReward = true
//                    fragments.add(MainRewardFragment())
//                } else firstObserveReward = false
//                updateAdapter()
//            }
//        }
    }

    fun updateAdapter() {
        firstObservePremium ?: return
        firstObserveReward ?: return
        if (fragments.size >= 2) {
            fragments.clear()
            fragments.add(PremiumProgressFragment())
            fragments.add(MainRewardFragment())
        }
        adapter.setItems(fragments)
        binding.rvProgress.adapter = adapter

    }

//    override fun onResume() {
//        fragments = mutableListOf(PremiumProgressFragment())
//        adapter = ProgressAdapter(this, fragments)
//        initProgressAdapter()
//        super.onResume()
//    }

    companion object INSTANCE {
        fun newInstance(): Fragment {
            return ProgressContainerFragment()
        }
    }
}