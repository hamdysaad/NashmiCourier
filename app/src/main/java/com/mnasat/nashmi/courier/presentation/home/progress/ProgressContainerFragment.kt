package com.mnasat.nashmi.courier.presentation.home.progress

import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentProgressContainerBinding
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseAFragment
import com.mnasat.nashmi.courier.presentation.finance.MainRewardFragment
import com.mnasat.nashmi.courier.presentation.home.adapters.ProgressAdapter
import com.mnasat.nashmi.courier.presentation.home.utils.ObserverFlag
import com.mnasat.nashmi.courier.presentation.premiumProgram.fragment.PremiumProgressFragment
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.RunningShiftSingle
import com.mnasat.nashmi.courier.presentation.reward.RewardViewModel
import org.koin.androidx.viewmodel.ext.android.sharedViewModel
import timber.log.Timber


class ProgressContainerFragment :
    CourierAppBaseAFragment<FragmentProgressContainerBinding>() {
    override val layoutRes: Int
        get() = R.layout.fragment_progress_container

    private val rewardViewModel by sharedViewModel<RewardViewModel>()

    val fragments = mutableListOf<Fragment>()
    val adapter = ProgressAdapter(this, fragments)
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
        childFragmentManager
        val layoutManager =
            LinearLayoutManager(requireActivity(), LinearLayoutManager.HORIZONTAL, false)
        binding.rvProgress.apply {
            this.layoutManager = layoutManager
            this.adapter = adapter
        }


        RunningShiftSingle.runningShiftLD.observe(this) {
            if (it != null) {
                firstObservePremium = true
                fragments.add(PremiumProgressFragment())
                updateAdapter()
            } else firstObservePremium = false
        }

        rewardViewModel.addRewardProgress.observe(this) { it1 ->
            if (it1) {
                firstObserveReward = true
                fragments.add(MainRewardFragment())
                updateAdapter()
            } else firstObserveReward = false
        }

    }

    fun updateAdapter() {
        firstObservePremium ?: return
        firstObserveReward ?: return
        adapter.setItems(fragments)
    }

    companion object INSTANCE {
        var fragmentInstance: Fragment? = null
        fun newInstance(): Fragment {
            if (fragmentInstance == null)
                fragmentInstance = ProgressContainerFragment()
            return fragmentInstance!!
        }
    }
}