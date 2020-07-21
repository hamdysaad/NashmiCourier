package base.shgardi.basestructure.App_base

import android.content.Context
import base.shgardi.basestructure.interfaces.IDialogLoading
import dmax.dialog.SpotsDialog

class SpotDialogLoading(val context: Context) : IDialogLoading {

    private var dialog: android.app.AlertDialog? = null

    init {
        init()
    }

    override fun init() {
        dialog = SpotsDialog.Builder().setCancelable(false).setContext(context).build()
    }

    override fun showLoading() {
        if (dialog?.isShowing == false) {
            dialog?.show()
        }
    }

    override fun hideLoading() {
        if (dialog?.isShowing == true) {
            dialog?.dismiss()
        }
    }
}