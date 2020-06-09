package com.mnasat.nashmi.courier.adapters

import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.RadioButton
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.OrderCancelReason
import com.mnasat.nashmi.courier.utilis.doToast


class CancellationReasonAdapter(
        private val listener: OrderCancelReasonClickListener,
        private val reasons: List<OrderCancelReason>,
        private val context: Context
) : androidx.recyclerview.widget.RecyclerView.Adapter<CancellationReasonAdapter.ViewHolder>() {
    var extraText: String? = ""

    fun getExtra(): String? {
        if (extraText.isNullOrEmpty()) {
            doToast(context, context.getString(R.string.please_add_extra_reason))
            return null
        }
        return extraText
    }

    override
    fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val layout = R.layout.item_reason_cancel_order

        val v = LayoutInflater
                .from(parent.context)
                .inflate(layout, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(viewHolder: ViewHolder, position: Int) {
        val reason = reasons[position]
        viewHolder.setOrderCancelReason(reason)

        if (reason.name == context.getString(R.string.other)) {
            viewHolder.setOtherCancelReason()
            viewHolder.etExtraCancel.addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(s: Editable?) {
                    extraText = s.toString()
                }

                override fun beforeTextChanged(
                        s: CharSequence?,
                        start: Int,
                        count: Int,
                        after: Int
                ) {
                }

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                }

            })
        } else
            viewHolder.setNormalCancelReason(reason)


        viewHolder.rbReason.setOnCheckedChangeListener { _, isChecked ->
            listener.onReasonChecked(position, isChecked)
        }
    }

    override fun getItemCount(): Int {
        return reasons.size
    }


    inner class ViewHolder(itemView: View) :
            androidx.recyclerview.widget.RecyclerView.ViewHolder(itemView) {
        var rbReason: RadioButton =
                itemView.findViewById(R.id.radio_button_reason_items) as RadioButton
        var etExtraCancel: EditText = itemView.findViewById(R.id.et_extra_cancel) as EditText


        fun setOrderCancelReason(reason: OrderCancelReason) {
            rbReason.isChecked = reason.isChecked
        }

        fun setOtherCancelReason() {
            rbReason.text = ""
            etExtraCancel.visibility = View.VISIBLE
        }

        fun setNormalCancelReason(reason: OrderCancelReason) {
            rbReason.text = reason.name
            etExtraCancel.visibility = View.GONE
        }


    }

    interface OrderCancelReasonClickListener {
        fun onReasonChecked(position: Int, isChecked: Boolean)
    }

}