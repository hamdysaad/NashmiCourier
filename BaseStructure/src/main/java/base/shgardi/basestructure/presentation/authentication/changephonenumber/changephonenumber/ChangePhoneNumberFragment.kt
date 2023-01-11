package base.shgardi.basestructure.presentation.authentication.changephonenumber.changephonenumber

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import base.shgardi.basestructure.R
import base.shgardi.basestructure.base.authentication.completeProfile.dialog.AuthCustomDialog
import base.shgardi.basestructure.base.authentication.completeProfile.dialog.AuthCustomDialogType
import base.shgardi.basestructure.base.authentication.login.dialog.SelectCountryCodeDialog
import base.shgardi.basestructure.databinding.FragmentChangePhoneNumberBinding
import base.shgardi.basestructure.presentation.authentication.AuthScreenName
import base.shgardi.basestructure.presentation.authentication.BaseAuthenticationFragment
import base.shgardi.basestructure.presentation.authentication.verifyaccount.CountryUiState
import base.shgardi.basestructure.presentation.authentication.verifyphonenumber.SmsType
import base.shgardi.basestructure.utils.ClickUtils
import base.shgardi.basestructure.utils.isInternetConnected
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ChangePhoneNumberFragment : BaseAuthenticationFragment<FragmentChangePhoneNumberBinding>(),
    ChangePhoneNumberInterface {

    override val layoutRes: Int
        get() = R.layout.fragment_change_phone_number

    override val authScreenName: AuthScreenName
        get() = AuthScreenName.ChangePhoneNumber

    private val viewModel by viewModels<ChangePhoneNumberViewModel>()
    private var selectedCountry = MutableLiveData(CountryUiState.createKSAObject())

    private val editTextWatcher = object : TextWatcher {
        override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

        }

        override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
        }

        override fun afterTextChanged(p0: Editable?) {
            if ((p0?.length ?: 0) > 9) {
                binding.btnConfirmChangePhone.isEnabled = true
                binding.btnConfirmChangePhone.setBackgroundResource(R.drawable.rounded_bg_outrageo_orange)
            } else {
                binding.btnConfirmChangePhone.isEnabled = false
                binding.btnConfirmChangePhone.setBackgroundResource(R.drawable.rounded_bg_dimmed)
            }
        }

    }


    override fun initUI(savedInstanceState: Bundle?) {
        binding.viewInterface = this
        binding.etConfirmNumber.addTextChangedListener(editTextWatcher)

        selectedCountry.observe(viewLifecycleOwner) {
            it?.let {
                binding.countryUiState = it
            }
        }
        getCurrentPhoneNumber()
        observeEvents()
        observeUiState()
    }

    private fun observeEvents() {
        viewModel.event.observe(viewLifecycleOwner) {
            it.getContentIfNotHandled()?.let { event ->
                when (event) {
                    is ChangePhoneNumberEvents.ShakePhoneEditText -> {
                        YoYo.with(Techniques.Shake).duration(500).playOn(binding.llConfirmNumber)
                    }
                    is ChangePhoneNumberEvents.ShowInvalidPhoneNumberDialog -> {
                        showInvalidPhoneNumberDialog()
                    }
                    is ChangePhoneNumberEvents.GoToVerificationScreen -> {
                        findNavController().navigate(
                            ChangePhoneNumberFragmentDirections.actionChangePhoneNumberFragmentToVerifyNewPhoneNumber(
                                event.validPhoneNumber,
                                event.isUsingFirebase,
                                SmsType.ValidatePhoneNumber,
                                authScreenName
                            )
                        )
                    }
                }
            }
        }
    }

    private fun showInvalidPhoneNumberDialog() {
        AuthCustomDialog().showDialog(
            requireActivity(),
            AuthCustomDialogType.CANT_CHANGE_PHONE_NUMBER
        )
    }

    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.map { it.isLoading }.distinctUntilChanged().collectLatest {
                    if (it) showDialogLoading()
                    else hideDialogLoading()
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collectLatest {
                    if (it.isError) {
                        it.errorMessage?.let { msg -> toast(msg) }
                            ?: toast(getString(it.errorResId))
                    }
                }
            }
        }
    }

    private fun getCurrentPhoneNumber() {
        showDialogLoading()
        viewModel.getCurrentUserPhoneNumber(
            onSuccess = {
                hideDialogLoading()
                selectedCountry.value = it.second
                binding.etCurrentNumber.setText(viewModel.setPhoneNumberWithoutCountryCode(it.first))
                binding.tvCountryCodeOldNumber.text = it.second.countryCode
                binding.tvCountryCodeOldNumber.setCompoundDrawablesWithIntrinsicBounds(
                    viewModel.setCountryCodeDrawable(it.second.countryCode), 0, 0, 0
                )
            },
            onError = {
                //Must never happen
                hideDialogLoading()
                toast(it ?: getString(R.string.anErrorOccured))
                requireActivity().finish()
            }
        )
    }

    override fun onCountryCodeBtnClicked() {
        SelectCountryCodeDialog().showDialogFragment(
            this.requireContext(),
            object : SelectCountryCodeDialog.CountryCodeListener {
                override fun onChooseKSA() {
                    selectedCountry.value = CountryUiState.createKSAObject()
                }

                override fun onChooseEG() {
                    selectedCountry.value = CountryUiState.createEGObject()
                }
            },
            selectedCountry.value?.countryCode
        )
    }

    override fun onConfirmBtnClicked() {
        if (!isInternetConnected(requireContext())) {
            toast(getString(R.string.no_internet_connection))
            return
        }

        ClickUtils.canClick {

            val currentPhone =
                binding.tvCountryCodeOldNumber.text.toString() + binding.etCurrentNumber.text.toString()
            val newPhoneNumber = binding.etConfirmNumber.text.toString()

            viewModel.changePhoneNumber(
                currentPhone,
                newPhoneNumber,
                selectedCountry.value!!.countryCode
            )

        }
    }

    override fun back() {
        requireActivity().finish()
    }
}