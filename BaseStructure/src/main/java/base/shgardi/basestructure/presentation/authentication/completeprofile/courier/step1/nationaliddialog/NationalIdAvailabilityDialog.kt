package base.shgardi.basestructure.presentation.authentication.completeprofile.courier.step1.nationaliddialog

import android.content.Context
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.Window
import base.shgardi.basestructure.R
import base.shgardi.basestructure.databinding.DialogNationalIdNotAvailableBinding
import com.google.android.material.bottomsheet.BottomSheetDialog

object NationalIdAvailabilityDialog {


    fun showDialog(
        context: Context,
        numberEncrypted: String? = "",
        navigateToLogin: (() -> Unit)? = null
    ) {

        val dialog = BottomSheetDialog(context)
        val binding = DialogNationalIdNotAvailableBinding.inflate(
            LayoutInflater.from(context),
            null,
            false
        )
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(binding.root)

        binding.btnConfirm.setOnClickListener {
            navigateToLogin?.invoke()
            dialog.dismiss()
        }

        binding.tvNationalIdNumber.text =
            String.format(
                context.getString(R.string.sorry_this_id_number_is_already_used_by_another_account_the_used_phone_number_s),
                numberEncrypted
            )

        val window = dialog.window
        window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        window?.setGravity(Gravity.BOTTOM)
        dialog.setCancelable(true)
        // window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window?.setWindowAnimations(R.style.DialogAnimationSlideUp)

        if (!dialog.isShowing)
            dialog.show()

    }
}



