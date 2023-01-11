package base.shgardi.basestructure.presentation.dialogs

import android.app.AlertDialog
import android.content.Context
import base.shgardi.basestructure.R

object SimpleErrorWithRetryDialog {

    fun show(context: Context, message: String, onRetry: () -> Unit, onCanceled: () -> Unit) {
        AlertDialog.Builder(context)
            .setMessage(message)
            .setCancelable(false)
            .setPositiveButton(R.string.retry) { p0, p1 ->
                onRetry.invoke()
                p0.dismiss()
            }
            .setNegativeButton(R.string.close) { p0, p1 ->
                p0.dismiss()
                onCanceled.invoke()
            }
            .create()
            .show()
    }
}