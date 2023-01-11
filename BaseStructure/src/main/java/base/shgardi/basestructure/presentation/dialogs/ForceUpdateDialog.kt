package base.shgardi.basestructure.presentation.dialogs

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import android.widget.ImageView
import androidx.core.view.isVisible
import base.shgardi.basestructure.R
import base.shgardi.basestructure.databinding.LayoutForceUpdateDialogBinding

object ForceUpdateDialog {

    fun showDialog(
        context: Context,
        shouldForce: Boolean,
        updateNow: () -> Unit,
        notNow: () -> Unit
    ) {

        val binding = LayoutForceUpdateDialogBinding.inflate(
            LayoutInflater.from(context),
            null,
            false
        )

        val dialog = Dialog(context)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setCanceledOnTouchOutside(false)
        dialog.setContentView(binding.root)

        val close = dialog.findViewById<ImageView>(R.id.iv_close)
        val btnNotNow = dialog.findViewById<Button>(R.id.btnNotNow)
        val btnUpdateNow = dialog.findViewById<Button>(R.id.btnUpdateNow)

        close?.isVisible = !shouldForce
        btnNotNow?.isVisible = !shouldForce

        close?.setOnClickListener {
            notNow()
            dialog.dismiss()
        }

        btnNotNow?.setOnClickListener {
            notNow()
            dialog.dismiss()
        }

        btnUpdateNow?.setOnClickListener {
            updateNow()
            if (!shouldForce) {
                dialog.dismiss()
            }
        }

        val window = dialog.window
        window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        window?.setGravity(Gravity.BOTTOM)
        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window?.setWindowAnimations(R.style.DialogAnimationSlideUp)
        dialog.show()
    }
}