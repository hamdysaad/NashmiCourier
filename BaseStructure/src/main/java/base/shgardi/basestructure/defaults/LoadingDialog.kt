package base.shgardi.basestructure.defaults

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import base.shgardi.basestructure.databinding.DialogLoadingBinding
import base.shgardi.basestructure.interfaces.IDialogLoading

class LoadingDialog(activity: Activity) : IDialogLoading {
    var dialog: Dialog? = null
    var context: Context? = null

    private lateinit var binding: DialogLoadingBinding

    init {
        dialog = Dialog(activity)
        context = activity
        binding = DialogLoadingBinding.inflate(
            LayoutInflater.from(context),
            null,
            false
        )
        init()
    }

    override fun init() {
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setContentView(binding.root)
        dialog?.setCancelable(false)

        dialog?.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog!!.window!!.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    override fun showLoading() {

        binding.circularProgressBar.visibility = View.VISIBLE
        //binding.avi.show()
        dialog?.show()
    }


    override fun hideLoading() {
        dialog?.dismiss()
    }


}