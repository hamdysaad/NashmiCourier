package base.shgardi.basestructure.presentation.finance.moneytransfer.dialogs

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import base.shgardi.basestructure.R
import base.shgardi.basestructure.databinding.TransferStatusDialogBinding
import base.shgardi.basestructure.presentation.finance.moneytransfer.listeners.StatusListeners
import base.shgardi.basestructure.presentation.finance.moneytransfer.ui_state.TransferStatusUiState
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class TransferStatusDialog : BottomSheetDialogFragment(), StatusListeners {
    lateinit var binding: TransferStatusDialogBinding
    lateinit var transferStatusUiState: TransferStatusUiState
    val args: TransferStatusDialogArgs by navArgs()
    override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
    ): View {
        binding =
                DataBindingUtil.inflate(inflater, R.layout.transfer_status_dialog, container, false)
        transferStatusUiState = TransferStatusUiState(args.walletTransferRequest)
        binding.uiState = transferStatusUiState
        binding.eventListener = this
        isCancelable = false

        return binding.root
    }

    override fun statusAction() {
        dismiss()
        findNavController().popBackStack(R.id.userWalletFragment, inclusive = false)
    }


}