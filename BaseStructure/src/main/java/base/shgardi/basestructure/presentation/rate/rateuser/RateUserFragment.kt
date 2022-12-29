package base.shgardi.basestructure.presentation.rate.rateuser

import android.os.Bundle
import android.view.LayoutInflater
import androidx.annotation.StringRes
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import base.shgardi.basestructure.R
import base.shgardi.basestructure.app_base.AppBaseFragment
import base.shgardi.basestructure.data.identity.UserType
import base.shgardi.basestructure.databinding.FragmentRateUserBinding
import base.shgardi.basestructure.image_url.imageCatalogUrl
import base.shgardi.basestructure.image_url.imageIdentityURL
import base.shgardi.basestructure.presentation.rate.RateOrderViewModel
import base.shgardi.basestructure.presentation.rate.UnratedOrderModel
import com.google.android.material.chip.Chip
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.map

@AndroidEntryPoint
class RateUserFragment : AppBaseFragment<FragmentRateUserBinding>() {


    override val layoutRes: Int
        get() = R.layout.fragment_rate_user

    private var user: UnratedOrderModel.User? = null
    private var position = 0
    private val viewModel by viewModels<RateUserViewModel>()
    private val rateOrderViewModel by activityViewModels<RateOrderViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requireArguments().let {
            user = it.getParcelable(USER)
            position = it.getInt(POSITION)
        }

    }

    override fun initUI(savedInstanceState: Bundle?) {
        if (user == null) {
            toast(getString(R.string.anErrorOccured))
            return
        }

        with(binding) {
            rateViewModel = viewModel
            rateLabel.setText(getRateLabel(user!!.userType))
            name.text = user!!.name
            userImage = user!!.image?.let { imageName ->
                (if (user!!.userType == UserType.STORE.typeId) imageCatalogUrl else imageIdentityURL)
                    .plus(imageName)
            }
        }

        viewModel.init(user!!.getRatingType())

        observeUiState()
        observeRequestingRate()
    }


    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launchWhenResumed {
            viewModel.tagUiState.map { it.isLoading }.distinctUntilChangedBy { it }.collectLatest {
                if (it) showDialogLoading() else hideDialogLoading()
            }
        }

        viewLifecycleOwner.lifecycleScope.launchWhenResumed {
            viewModel.tagUiState.collect {
                if (it.isError) {
                    toast(it.errorMessage ?: getString(it.errorResId))
                } else {
                    it.rateName?.let { resId -> binding.rateTitle.setText(resId) }
                    updateTags(it.tags)
                }
            }
        }
    }

    private fun observeRequestingRate() {
        rateOrderViewModel.requestRateResultObserversList[position].observe(viewLifecycleOwner) {
            it?.getContentIfNotHandled()?.let {
                if (viewModel.canGoNext()) {
                    rateOrderViewModel.goNext(
                        viewModel.getRateResult().copy(
                            ratedUserId = user!!.id,
                            ratedUserTypeId = user!!.userType
                        )
                    )
                }
            }
        }
    }

    private fun updateTags(tags: List<RatingTagUiState>) {
        viewModel.clearSelectedTags()
        binding.chipGpRow.removeAllViews()

        tags.forEach {

            val chip = LayoutInflater.from(requireContext()).inflate(
                R.layout.rate_chip_item, binding.chipGpRow, false
            ) as Chip

            chip.text = it.text
            chip.setOnCheckedChangeListener { _, isChecked ->
                it.onClick(isChecked)
            }

            binding.chipGpRow.addView(chip)
        }

    }


    @StringRes
    private fun getRateLabel(userType: Int): Int {
        return when (userType) {
            UserType.DRIVER.typeId -> R.string.label_rate_driver
            UserType.USER.typeId -> R.string.label_rate_user
            else -> R.string.label_rate_store
        }
    }

    override fun onResume() {
        super.onResume()
        binding.root.requestLayout()
    }


    companion object {

        const val USER = "user"
        const val POSITION = "position"

        fun newInstance(user: UnratedOrderModel.User, position: Int): RateUserFragment {
            return RateUserFragment().apply {
                arguments = Bundle().apply {
                    putParcelable(USER, user)
                    putInt(POSITION, position)
                }
            }
        }
    }

}