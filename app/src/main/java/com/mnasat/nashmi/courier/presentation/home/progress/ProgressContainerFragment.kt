package com.mnasat.nashmi.courier.presentation.home.progress

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.shgardi.network.Status
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentProgressContainerBinding
import com.mnasat.nashmi.courier.gone
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseAFragment
import com.mnasat.nashmi.courier.presentation.home.adapters.ProgressAdapter
import com.mnasat.nashmi.courier.presentation.home.containers.progress.ProgressTypeEnum
import com.mnasat.nashmi.courier.presentation.home.orderpanel.OrderPanelViewModel
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.RunningShiftSingle
import com.mnasat.nashmi.courier.presentation.reward.RewardViewModel
import com.mnasat.nashmi.courier.visible
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@Deprecated("")
@AndroidEntryPoint
class ProgressContainerFragment : CourierAppBaseAFragment<FragmentProgressContainerBinding>() {

    private var progressDelay: Boolean = false
    override val layoutRes: Int
        get() = R.layout.fragment_progress_container

    private val rewardViewModel by activityViewModels<RewardViewModel>()

    @Inject
    lateinit var runningShiftSingle: RunningShiftSingle
    private val orderPanelVM by activityViewModels<OrderPanelViewModel>()

    var fragmentTypes = mutableListOf<String>()
    private var progressAdapter: ProgressAdapter? = null


    //make sure all observers observed
    var isObservePremium: Boolean? = null
    var isObserveReward: Boolean? = null

    override fun initUI(savedInstanceState: Bundle?) {
        Timber.e("initUI")
        rewardViewModel.getRewardProgress()
        initProgressAdapter()
        initDriverStatusState()
    }

    private fun initDriverStatusState() {
        lifecycleScope.launchWhenResumed {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                orderPanelVM.driverStatusStatus.collectLatest {
                    Timber.e("driverStatusStatus $it")
                    when (it.status) {
                        Status.LOADING -> {}
                        Status.SUCCESS -> {
                            if (it.data?.isOn == true)
                                binding.root.visible()
                            else
                                binding.root.gone()
                        }
                        else -> {
                        }
                    }
                }
            }
        }
    }

    private fun initProgressAdapter() {
        Timber.e("initProgressAdapter")

        // clean adapter when back again
        progressAdapter = ProgressAdapter(this, fragmentTypes)
        val layoutManager =
            LinearLayoutManager(requireActivity(), LinearLayoutManager.HORIZONTAL, false)
        binding.rvProgress.apply {
            this.layoutManager = layoutManager
        }

        runningShiftSingle.runningShiftLD.observe(this) {
            Timber.e(" RunningShiftSingle.runningShiftLD.observe $it")
            isObservePremium = it != null
            updateAdapter()
        }

        lifecycleScope.launch() {
            rewardViewModel.rewardProgressFlowState.collect {
                if (it.status != Status.SUCCESS) return@collect
                isObserveReward = it.data != null
                updateAdapter()
            }
        }
    }


    @Synchronized
    private fun updateAdapter() {
        Timber.e("updateAdapter progressDelay $progressDelay")
        try {
            if (progressDelay) return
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

            Timber.e("fragments after : ${childFragmentManager.fragments}")

            if (isObservePremium)
                fragmentTypes.add(ProgressTypeEnum.PREMIUM.type)

            if (isObserveReward)
                fragmentTypes.add(ProgressTypeEnum.REWARD.type)

            fragmentTypes.sortBy { it }
            val distinctFragments = fragmentTypes.distinct() // make sure add unique types
            Timber.e("updateAdapter setItems")
            progressAdapter?.setItems(distinctFragments)
            binding.rvProgress.adapter = progressAdapter
            progressDelay = true
            Handler(Looper.getMainLooper()).postDelayed({
                progressDelay = false
            }, 3 * 1000L)
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        progressDelay = false
    }


    companion object {
        fun startFragment(
            childFragmentManager: FragmentManager,
            id: Int,
            tag: String
        ) {
            Timber.e("addProgressBarContainerFragment , tag : $tag")

            val fragments = childFragmentManager.fragments
            val bt = childFragmentManager.beginTransaction()
            Timber.e("fragments : $fragments")
            fragments.forEach {
                val f = childFragmentManager.findFragmentByTag(tag)
                f?.let { it1 -> bt.remove(it1) }
                bt.commitNow()
            }
            Timber.e("fragments after : ${childFragmentManager.fragments}")

            childFragmentManager
                .beginTransaction()
                .replace(
                    id,
                    ProgressContainerFragment(),
                    tag
                ).commit()
        }
    }
}