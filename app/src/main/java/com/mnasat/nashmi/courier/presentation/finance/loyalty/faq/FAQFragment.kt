package com.mnasat.nashmi.courier.presentation.finance.loyalty.faq

import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import base.coreresource.BaseColors
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.LoyaltyFragmentFaqBinding
import com.shgardi.basecore.presentation.bases.NavigationBaseFragment
import com.shgardi.basecore.presentation.extensions.showErrorMsgDialog
import com.shgardi.basecore.presentation.utils.setupStatusBar
import com.shgardi.network.Status
import dagger.hilt.android.AndroidEntryPoint
import shgardi.finance.loyalty.presentation.faq.adapter.LoyaltyFaqExpandableAdapter

@AndroidEntryPoint
class FAQFragment : NavigationBaseFragment<LoyaltyFragmentFaqBinding>() {

    private val faqViewModel by viewModels<LoyaltyFaqViewModel>()
    private lateinit var faqAdapter: LoyaltyFaqExpandableAdapter

    override fun observeAPICall() {
        lifecycleScope.launchWhenResumed {
            faqViewModel.faqFlowState.collect {
                when (it.status) {
                    Status.ERROR -> {
                        hideLoading()
                        showErrorMsgDialog(it.message)
                    }
                    Status.SUCCESS -> {
                        hideLoading()
                        faqAdapter = LoyaltyFaqExpandableAdapter(requireContext(), it.data)
                        binding.rvFaq.adapter = faqAdapter
                    }
                    else -> {}
                }

            }
        }
    }

    private fun hideLoading() {
        binding.contentLoading.shimmerFrameLayout.visibility = View.GONE
    }

    override val layoutRes: Int
        get() = R.layout.loyalty_fragment_faq

    override fun onStart() {
        super.onStart()
        setupStatusBar(BaseColors.shgardi_status_bar_color, requireActivity())
    }
}