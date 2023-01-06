package base.shgardi.basestructure.wallet

import android.os.Bundle
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import base.shgardi.basestructure.R
import base.shgardi.basestructure.app_base.toolbar.BackToolbarFragment
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.databinding.FragmentChargeCodeWalletBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ChargeWalletWithCodeFragment : BackToolbarFragment<FragmentChargeCodeWalletBinding>() {

    override val title: String
        get() = getString(R.string.charge_code)

    override val titleBold: Boolean
        get() = true

    private val walletViewModel: WalletViewModel by viewModels()

    override val layoutRes: Int
        get() = R.layout.fragment_charge_code_wallet


    override fun initUI(savedInstanceState: Bundle?) {

        binding.chargeCode.doOnTextChanged { text, start, before, count ->
            binding.chargeNow.isEnabled = text?.length ?: 0 > 0
        }

        binding.chargeNow.setOnClickListener {
            walletViewModel.chargeWalletWithCode(binding.chargeCode.text.toString())
        }

        lifecycleScope.launchWhenResumed {
            walletViewModel.chargeWithCodeFlowState.collect {
                when (it.status) {
                    Status.SUCCESS -> {
                        hideDialogLoading()
                        ChargeWalletByCodeSuccessDialog().showDialog(
                            requireContext(),
                            it.data?.amount
                        ) {
                            findNavController().popBackStack()
                        }
//                        showSuccessMsgDialog(getString(R.string.code_added_successfully))
//                        delay(1000)
                    }
                    Status.ERROR -> {
                        hideDialogLoading()
                        showErrorMsgDialog(it.message ?: getString(R.string.anErrorOccured))
                    }
                    Status.LOADING -> showDialogLoading()
                    else -> {}
                }
            }
        }

    }


}