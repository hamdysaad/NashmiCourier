package com.mnasat.nashmi.courier.clean.presentation.order_process.reassign.underproccessing

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.FragmentManager
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentRequestUnderProccessingDialogBinding
import com.shgardi.basecore.utils.setSafeOnClickListener

class RequestApprovedDialogFragment : RequestUnderProcessingDialogFragment() {


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.titleTV.text = getString(R.string.title_request_has_been_applied)
    }

    companion object {

        private const val TAG = "RequestApprovedDialogFragment"

        fun show(fragmentManager: FragmentManager) {
            RequestApprovedDialogFragment().show(fragmentManager, TAG)
        }
    }

}