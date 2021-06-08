package com.mnasat.nashmi.courier.presentation.orders

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.adapters.OrderDetailsAdapter
import com.mnasat.nashmi.courier.revamp.order.CustomItemHandler
import com.mnasat.nashmi.courier.utilis.setImage
import kotlinx.android.synthetic.main.layout_new_order_item.view.*

class FinalOrderDetailsAdapter(
    var items: MutableList<CustomItemHandler>,
    var mContext: Context,
    var isAccepted: Boolean = true
) : RecyclerView.Adapter<FinalOrderDetailsAdapter.ViewHolder>() {

    companion object {
        val TAG = OrderDetailsAdapter::class.simpleName
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
//        val v = LayoutInflater.from(parent.context).inflate(R.layout.order_details_item, parent, false)
        return ViewHolder(
            LayoutInflater.from(parent.context)
                .inflate(R.layout.layout_new_order_item, parent, false)
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        holder.apply {
            setImage(item.image, ivItemImage, mContext)

            tvMainPrice.isVisible = isAccepted
            tvTotalPrice.isVisible = isAccepted

            tvQuantity.text = "${item.quantity}x"
            tvMainName.text = item.itemName
            tvMainItemSize.text = item.sandSize
            tvMainNotes.text = item.note
            tvMainPrice.text = "${item.sandwichPrice} ${mContext.getString(R.string.sar)}"
            tvTotalPrice.text = "${item.totalPrice} ${mContext.getString(R.string.sar)}"

            cl_notes.isVisible = !item.note.isNullOrEmpty()
            view3.isVisible = !item.note.isNullOrEmpty()

            rvAdditions.isVisible = !item.additions.isNullOrEmpty()
            iv_plus.isVisible = !item.additions.isNullOrEmpty()
            view1.isVisible = !item.additions.isNullOrEmpty()

            rvAdditions.apply {
                layoutManager = LinearLayoutManager(mContext)
                adapter = AdditionsRemovalsAdapter(item.additions, mContext, isAccepted)
            }

            rvRemovals.isVisible = !item.removals.isNullOrEmpty()
            iv_minus.isVisible = !item.removals.isNullOrEmpty()
            view2.isVisible = !item.removals.isNullOrEmpty()

            rvRemovals.apply {
                layoutManager = LinearLayoutManager(mContext)
                adapter = AdditionsRemovalsAdapter(item.removals, mContext, isAccepted)
            }


        }


    }

    override fun getItemCount(): Int {
        return items.size
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivItemImage: ImageView = itemView.iv_item_image
        val iv_plus: ImageView = itemView.iv_plus
        val iv_minus: ImageView = itemView.iv_minus
        val tvQuantity: TextView = itemView.tvQuantity
        val tvMainName: TextView = itemView.tvMainName
        val tvMainItemSize: TextView = itemView.tvMainItemSize
        val tvMainPrice: TextView = itemView.tvMainPrice
        val tvTotalPrice: TextView = itemView.tvTotalPrice
        val tvMainNotes: TextView = itemView.tvMainNotes
        val cl_notes: ConstraintLayout = itemView.cl_notes
        val rvAdditions: RecyclerView = itemView.rv_addtions
        val rvRemovals: RecyclerView = itemView.rv_removals
        val view1: View = itemView.view1
        val view2: View = itemView.view2
        val view3: View = itemView.view3
    }

    interface OnItemClickListener {
        fun onOrderDetailsItemClick(pos: Int)
    }
}