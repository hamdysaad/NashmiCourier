package com.mnasat.nashmi.courier.adapters

import android.content.Context
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioButton
import android.widget.TextView

import com.mnasat.nashmi.courier.R

abstract class RadioAdapter<Any>(private val mContext: Context, var mItems: List<Any>, internal var mListener: OnRadiobuttonItemClick) : androidx.recyclerview.widget.RecyclerView.Adapter<RadioAdapter<Any>.ViewHolder>() {
    var mSelectedItem = -1

    interface OnRadiobuttonItemClick {
        fun onRadioButtonItemClick(position: Int)
    }

    override fun onBindViewHolder(viewHolder: RadioAdapter<Any>.ViewHolder, position: Int) {
        viewHolder.mRadio.isChecked = position == mSelectedItem
    }

    override fun getItemCount(): Int {
        return mItems.size
    }

    override fun onCreateViewHolder(viewGroup: ViewGroup, i: Int): RadioAdapter<Any>.ViewHolder {
        val inflater = LayoutInflater.from(mContext)
        val view = inflater.inflate(R.layout.rb_view_item, viewGroup, false)
        return ViewHolder(view)
    }

    inner class ViewHolder(inflate: View) : androidx.recyclerview.widget.RecyclerView.ViewHolder(inflate) {

        var mRadio: RadioButton = inflate.findViewById(R.id.radio)
        var mText: TextView = inflate.findViewById(R.id.txtReason)

        init {
            val clickListener = { v : View ->
                mSelectedItem = adapterPosition
                notifyDataSetChanged()
                mListener.onRadioButtonItemClick(mSelectedItem)
            }
            itemView.setOnClickListener(clickListener)
            mRadio.setOnClickListener(clickListener)
        }
    }
}
