package base.shgardi.basestructure.presentation.dialogs

import android.app.Dialog
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.ColorRes
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import base.shgardi.basestructure.R
import base.shgardi.basestructure.databinding.DialogShgardiStyleBinding

abstract class ShgardiStyleDialog(context: Context) {

    abstract val iconRes: Int
    abstract val titleStyle: TextStyle
    abstract val subTitleStyle: TextStyle
    abstract val messageStyle: TextStyle
    abstract val doneBtnStyle: DialogButtonStyle


    var dialog: Dialog = Dialog(context)
    val binding = DialogShgardiStyleBinding.inflate(
        LayoutInflater.from(context),
        null,
        false
    )

    init {
        initUi()
    }

    open fun initUi() {
        dialog.setContentView(binding.root)

        binding.tvTitle.apply {
            titleStyle.textRes?.let { setText(it) }
            visibility = titleStyle.visibility
        }

        binding.image.setImageResource(iconRes)

        binding.subTitle.apply {
            subTitleStyle.textRes?.let { setText(it) }
            visibility = subTitleStyle.visibility
        }

        binding.tvMessage.apply {
            messageStyle.textRes?.let { setText(it) }
            visibility = messageStyle.visibility
        }

        binding.btnDone.apply {
            setText(doneBtnStyle.textRes)
            backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(
                    context,
                    doneBtnStyle.backgroundTint
                )
            )
            visibility = doneBtnStyle.visibility
            setOnClickListener {
                dialog.dismiss()
            }
        }


    }

    open fun showDialog(onDismiss: () -> Unit) {

        dialog.setCancelable(false)
        dialog.setCanceledOnTouchOutside(false)

        dialog.setOnDismissListener {
            onDismiss.invoke()
        }

        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

        if (!dialog.isShowing) {
            dialog.show()
        }
    }

    open fun dismiss() {
        if (dialog.isShowing)
            dialog.dismiss()
    }

    data class DialogButtonStyle(
        @StringRes val textRes: Int,
        @ColorRes val backgroundTint: Int = R.color.grain_yellow,
        val visibility: Int = View.VISIBLE
    )

    data class TextStyle(
        @StringRes val textRes: Int? = null,
        val visibility: Int = View.VISIBLE
    )

}