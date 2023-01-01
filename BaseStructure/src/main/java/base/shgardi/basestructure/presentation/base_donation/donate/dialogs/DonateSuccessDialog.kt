package base.shgardi.basestructure.presentation.base_donation.donate.dialogs

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.DialogFragment
import androidx.navigation.fragment.navArgs
import base.shgardi.basestructure.R
import base.shgardi.basestructure.databinding.DonateSuccessDialogBinding

class DonateSuccessDialog : DialogFragment() {
    lateinit var binding: DonateSuccessDialogBinding
    private val donateSuccessDialogArgs: DonateSuccessDialogArgs by navArgs()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.PauseDialog)
    }
    override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
    ): View {
        dialog?.window?.setBackgroundDrawableResource(R.drawable.center_dialog_background)

        binding = DataBindingUtil.inflate(inflater, R.layout.donate_success_dialog, container, false)
        binding.donateSuccessBody.text = String.format(getString(R.string.donate_success_body), donateSuccessDialogArgs.charityName)
        binding.btnOk.setOnClickListener {
            activity?.finish()
            dismiss() }
        return binding.root
    }

}