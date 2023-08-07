package shgardi.finance.wallet.presentation.dialogs

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.View
import android.view.Window
import android.widget.Button
import android.widget.RadioButton
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import com.google.android.material.bottomsheet.BottomSheetDialog
import shgardi.finance.wallet.R
import shgardi.finance.wallet.data.dto.ClaimResponse
import shgardi.finance.wallet.presentation.WalletCourierActivity
import shgardi.finance.wallet.presentation.withdraw.bankaccount.WithDrawActivity

class WithDrawAvailableServicesDialog(val activity: Activity) {

    var dialog: Dialog? = null
    var ncb: ClaimResponse? = null
    var stc: ClaimResponse? = null
    private var walletValue: Double = 0.0
    private var cl_ncb: ConstraintLayout? = null
    private var cl_stc: ConstraintLayout? = null
    private var btnConfirm: Button? = null
    private var radioButtonNcb: RadioButton? = null
    private var radioButtonStc: RadioButton? = null
    var context: Context? = null

    var textVat: TextView? = null

    init {
        init()
    }

    fun init() {
        dialog = BottomSheetDialog(activity)
        context = activity
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setContentView(R.layout.withdraw_services_dialog)
        dialog?.setCancelable(true)


        cl_ncb = dialog?.findViewById(R.id.cl_ncb)
        cl_stc = dialog?.findViewById(R.id.cl_stc)
        btnConfirm = dialog?.findViewById(R.id.btnConfirmService)
        radioButtonNcb = dialog?.findViewById(R.id.radioButtonNcb)
        radioButtonStc = dialog?.findViewById(R.id.radioButtonStc)
        textVat = dialog?.findViewById(R.id.type_tip)

        radioButtonNcb?.setOnClickListener {
            cl_ncb?.performClick()
        }

        radioButtonStc?.setOnClickListener {
            cl_stc?.performClick()
        }

        cl_ncb?.setOnClickListener {
            radioButtonNcb?.isChecked = true
            radioButtonStc?.isChecked = false
            btnConfirm?.isEnabled = true
        }

        cl_stc?.setOnClickListener {
            radioButtonStc?.isChecked = true
            radioButtonNcb?.isChecked = false
            btnConfirm?.isEnabled = true
        }

        btnConfirm?.setOnClickListener {
            val intent = Intent(context, WithDrawActivity::class.java)
            if (radioButtonNcb?.isChecked == true)
                intent.putExtra("destination", "accounts")
            if (radioButtonStc?.isChecked == true) {
                intent.putExtra("destination", "StcFragment")
            }
            intent.putExtra("ClaimResponse", stc)
            intent.putExtra("minTransaction", stc?.getMinTransaction())
            intent.putExtra("maxTransaction", stc?.getMaxTransaction())
            intent.putExtra("walletValue", walletValue)

            (activity as? WalletCourierActivity)?.startActivity(intent)
            dialog?.dismiss()

        }

        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

    }

    fun showDialog(ncb: ClaimResponse?, stc: ClaimResponse?, walletValue: Double) {
        if (ncb?.isAvailable == false)
            cl_ncb?.visibility = View.GONE

        if (stc?.isAvailable == false)
            cl_stc?.visibility = View.GONE

        this.ncb = ncb
        this.stc = stc


        textVat?.text = String.format(
            context?.getString(R.string.transaction_fee).orEmpty(),
            stc?.commission?.toString()?.plus(" ").plus(if (stc?.isPrecentage == true) "%" else activity.getString(R.string.sar))
        )
        this.walletValue = walletValue
        if (dialog?.isShowing == true) return

        if (!activity.isFinishing)
            if (!dialog?.isShowing!!)
                dialog?.show()
    }
}