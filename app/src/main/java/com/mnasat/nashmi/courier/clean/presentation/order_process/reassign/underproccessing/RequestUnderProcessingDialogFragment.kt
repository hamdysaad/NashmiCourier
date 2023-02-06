package com.mnasat.nashmi.courier.clean.presentation.order_process.reassign.underproccessing

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.FragmentManager
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.mnasat.nashmi.courier.databinding.FragmentRequestUnderProccessingDialogBinding
import com.shgardi.basecore.utils.setSafeOnClickListener

class RequestUnderProcessingDialogFragment : BottomSheetDialogFragment() {

    private lateinit var binding: FragmentRequestUnderProccessingDialogBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentRequestUnderProccessingDialogBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnConfirm.setSafeOnClickListener {
            if (isAdded) dismiss()
        }

        binding.startIcon.setSafeOnClickListener {
            if (isAdded) dismiss()
        }
    }

    companion object {

        private const val TAG = "RequestUnderProcessingD"

        fun show(fragmentManager: FragmentManager) {
            RequestUnderProcessingDialogFragment().show(fragmentManager, TAG)
        }
    }

}