package com.mnasat.nashmi.courier.clean.presentation.order_process.reassign.beforesubmit

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.FragmentManager
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.mnasat.nashmi.courier.clean.presentation.order_process.reassign.reasonslist.ReassignReasonsFragment
import com.mnasat.nashmi.courier.databinding.FragmentBeforeResubmitDialogBinding
import com.shgardi.basecore.utils.setSafeOnClickListener

class BeforeSubmitReassignRequestDialogFragment : BottomSheetDialogFragment() {


    private lateinit var binding: FragmentBeforeResubmitDialogBinding


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentBeforeResubmitDialogBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnYes.setSafeOnClickListener {
            dismiss()
            ReassignReasonsFragment.show(
                activity?.supportFragmentManager ?: return@setSafeOnClickListener
            )
        }

        binding.btnNo.setSafeOnClickListener {
            if (isAdded) dismiss()
        }

        binding.startIcon.setSafeOnClickListener {
            if (isAdded) dismiss()
        }
    }


    companion object {

        private const val TAG = "BeforeSubmitReassignReq"

        fun show(fragmentManager: FragmentManager) {
            BeforeSubmitReassignRequestDialogFragment().show(fragmentManager, TAG)
        }
    }

}