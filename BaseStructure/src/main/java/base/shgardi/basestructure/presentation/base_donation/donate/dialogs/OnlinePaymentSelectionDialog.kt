package base.shgardi.basestructure.presentation.base_donation.donate.dialogs

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import base.shgardi.basestructure.R
import base.shgardi.basestructure.databinding.DialogOnlineSelectionPaymentBinding
import base.shgardi.basestructure.online_payment.HyperPayMethodType
import base.shgardi.basestructure.utils.doToast
import com.google.android.material.bottomsheet.BottomSheetDialog

class OnlinePaymentSelectionDialog {

    private var context: Context? = null
    private var binding: DialogOnlineSelectionPaymentBinding? = null
    private var selectedPaymentType: HyperPayMethodType? = null
    private lateinit var onPayClickCallback: (HyperPayMethodType?) -> Unit
    var dialog: Dialog? = null
    private var confirmBtn: Button? = null
    private var close: ImageView? = null
    private var tvBalanceP1: TextView? = null
    private var tvBalanceP2: TextView? = null

    fun showDialog(
        context: Context,
        price: Double,
        submitTextWithValue: Boolean = true,
        onPayClickCallback: (HyperPayMethodType?) -> Unit
    ) {

        if (dialog?.isShowing == true) return

        selectedPaymentType = null

        this.context = context

        dialog = BottomSheetDialog(context)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setCancelable(false)
        dialog?.setCanceledOnTouchOutside(true)


        val view = DialogOnlineSelectionPaymentBinding.inflate(LayoutInflater.from(context)).let {

            it.dialog = this

            binding = it

            if (submitTextWithValue)
                binding?.confirmBtn?.text = String.format(
                    context.getString(R.string.confirmPayFormat),
                    price.toString() + context.getString(R.string.sar)
                )
            else
                binding?.confirmBtn?.text = String.format(context.getString(R.string.confirm))

            it.root
        }

        dialog?.setContentView(view)

        this.onPayClickCallback = onPayClickCallback

        close = dialog?.findViewById(R.id.iv_close)
        confirmBtn = dialog?.findViewById(R.id.confirmBtn)

        confirmBtn?.setOnClickListener {

            if (selectedPaymentType == null) {
                doToast(context, context.getString(R.string.please_select_payment_type))
                return@setOnClickListener
            }

            dialog?.dismiss()
            onPayClickCallback.invoke(selectedPaymentType)
        }

        close?.setOnClickListener {
            dialog?.dismiss()
        }

        val window = dialog?.window
        window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog?.show()
    }


    fun selectPaymentMethod(payMethod: Int) {


        when (payMethod) {

            7 -> {
                selectedPaymentType = HyperPayMethodType.VisaMaster

                binding?.visaFL?.background =
                    context?.let { ContextCompat.getDrawable(it, R.drawable.bg_border_package) }
                binding?.madaFL?.background = null
                binding?.masterFL?.background = null

            }
            8 -> {
                selectedPaymentType = HyperPayMethodType.VisaMaster

                binding?.masterFL?.background =
                    context?.let { ContextCompat.getDrawable(it, R.drawable.bg_border_package) }
                binding?.madaFL?.background = null
                binding?.visaFL?.background = null

            }
            9 -> {
                selectedPaymentType = HyperPayMethodType.Mada
                binding?.madaFL?.background =
                    context?.let { ContextCompat.getDrawable(it, R.drawable.bg_border_package) }
                binding?.visaFL?.background = null
                binding?.masterFL?.background = null

            }

        }
    }

    fun dismiss() {
        dialog?.dismiss()
    }
}