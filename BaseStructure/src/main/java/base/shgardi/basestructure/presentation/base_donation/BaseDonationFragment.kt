package base.shgardi.basestructure.presentation.base_donation

import android.os.Bundle
import android.view.View
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import base.shgardi.basestructure.R
import base.shgardi.basestructure.app_base.AppBaseFragment
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.databinding.FragmentHomeDonationBannerBinding
import base.shgardi.basestructure.presentation.base_donation.donate.AbstractDonationActivity
import base.shgardi.basestructure.presentation.base_donation.event_listener.HomeDonateListener
import base.shgardi.basestructure.presentation.base_donation.viewModel.DonationViewModel

 abstract class BaseDonationFragment<T : AbstractDonationActivity>
     : AppBaseFragment<FragmentHomeDonationBannerBinding>(), HomeDonateListener {

    private val donationViewModel by activityViewModels<DonationViewModel>()

    override val layoutRes: Int
        get() = R.layout.fragment_home_donation_banner

    override fun initUI(savedInstanceState: Bundle?) {
        setupObservers()
    }

    private fun setupObservers() {
        lifecycleScope.launchWhenResumed {
            donationViewModel.donationPartnersFlowState.collect {
                if (it.status == Status.SUCCESS) {
                    val partner = it.data
                    partner ?: return@collect
                    binding.donateBanner.visibility = View.VISIBLE
                    binding.uiState = partner
                    binding.eventListener = this@BaseDonationFragment
                }
            }
        }
    }

    override fun donateNow() {
        val bundle = Bundle()
        bundle.putParcelable("donate_state", binding.uiState)
        AbstractDonationActivity.startDonationActivity(activity, bundle , getDonationClassName())
    }

     abstract fun getDonationClassName(): Class<T>
}