package com.mnasat.nashmi.courier.presentation.courierprofile


import android.content.Intent
import android.os.Bundle
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentPersonalProfileNewBinding
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.authentication.changephonenumber.CourierChangePhoneNumberActivity
import com.mnasat.nashmi.courier.presentation.home.main.MainActivity
import com.mnasat.nashmi.courier.presentation.authentications.ChangePasswordActivity
import com.mnasat.nashmi.courier.presentation.authentication.verifyemail.CourierVerifyEmailActivity
import com.mnasat.nashmi.courier.presentation.base.CourierBaseBackFragment
import com.mnasat.nashmi.courier.presentation.utiles.setAppViewDirection
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel


class CourierProfileFragment : CourierBaseBackFragment<FragmentPersonalProfileNewBinding>(),
    CourierProfileInterface {


    val viewModel by viewModel<CourierProfileViewModel>()

    override val layoutRes: Int
        get() = R.layout.fragment_personal_profile_new

    override fun initUI(savedInstanceState: Bundle?) {
        observeUiState()

        binding.root.layoutDirection = setAppViewDirection()

        binding.lifecycleOwner = viewLifecycleOwner
        binding.viewInterface = this
    }

    override fun onEditPhoneNumberClicked() {
        CourierChangePhoneNumberActivity.start(requireContext())
    }

    override fun onEditPasswordClicked() {
        startActivity(Intent(requireActivity(), ChangePasswordActivity::class.java))
    }

    override fun onEditDocumentClicked() {
        MainActivity.instance?.navController?.navigate(R.id.editDocumentsFragment)
    }

    override fun onEditEmailClicked() {
            CourierVerifyEmailActivity.start(
                context = requireContext(),
                openHomeWhenClose = false,
                openOnEnterConfirmEmailScreen = true
            )
    }

    private fun observeUiState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.map { it.isLoading }.distinctUntilChanged().collectLatest {
                    if (it) showDialogLoading()
                    else hideDialogLoading()
                }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collectLatest {
                    binding.user = it.user
                    val areaInfoStr = "${getString(R.string.ksa)}, ${it.area.city}, ${it.area.area}"
                    binding.tvAddress.text = areaInfoStr
                }
            }
        }


        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.distinctUntilChangedBy { it.isError }.collectLatest {
                    if (it.isError) {
                        it.errorMessage?.let { msg -> toast(msg) }
                            ?: toast(getString(it.errorId))
                    }
                }
            }
        }

    }

    override fun onStart() {
        super.onStart()
        viewModel.refreshUserProfile()
    }


    override val title: String?
        get() = context?.getString(R.string.edit_profile)


}
