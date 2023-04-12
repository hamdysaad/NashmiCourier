package com.mnasat.nashmi.courier.presentation.orders.orderprocess


import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.OrderDetailsItemBinding
import com.mnasat.nashmi.courier.presentation.models.OrderItemModel
import com.mnasat.nashmi.courier.presentation.models.OrderType
import com.mnasat.nashmi.courier.presentation.photoviewer.PhotoViewActivity
import com.mnasat.nashmi.courier.presentation.utiles.PHOTO_URL
import com.mnasat.nashmi.courier.presentation.utiles.handleImageUrl
import com.shgardi.basecore.data.utils.images.ImageLoader

/**
 * Created by shehab on 1/29/2018.
 */

class OrderDetailsAdapter(
    var items: ArrayList<OrderItemModel>,
    var mContext: Context,
    internal var mListener: OnItemClickListener? = null,
    val orderType: Int = OrderType.NORMAL
) : androidx.recyclerview.widget.RecyclerView.Adapter<OrderDetailsAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            OrderDetailsItemBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.tvQuantity.text = items[position].quantity.toString()


        holder.tvDetails.text = if ((!items[position].itemDetailsModel?.getName()
                .isNullOrEmpty()) && orderType == OrderType.FOOD
        ) items[position].itemDetailsModel?.getName() else items[position].name

        val imageUrl = handleImageUrl(items[position].imageUrl)


        Glide.with(mContext).load(imageUrl).into(holder.ivOrderImage)
        ImageLoader.loadImageUrl(
            holder.ivOrderImage,
            imageUrl,
            ContextCompat.getDrawable(mContext, R.drawable.placeholder_order_image),
            ContextCompat.getDrawable(mContext, R.drawable.placeholder_order_image),
            false
        )

        if (!items[position].itemDetail.isNullOrEmpty() && orderType == OrderType.FOOD) {
            if (!items[position].itemDetailsModel?.itemDetails.isNullOrEmpty()) {

                val note =
                    if (!items[position].note.isNullOrEmpty()) "\n ${mContext.getString(R.string.notes)}: ${items[position].note}" else ""

                holder.tvOptions.visibility = View.VISIBLE
                holder.tvOptions.text = items[position].itemDetailsModel?.itemDetails?.plus(note)
            } else {
                var textOptions = ""

                if (!items[position].itemDetailsModel?.additions.isNullOrEmpty()) {
                    holder.tvOptions.visibility = View.VISIBLE
                    for (i in items[position].itemDetailsModel?.additions?.indices!!) {
                        if (i == 0) {
                            textOptions = "${mContext.getString(R.string.add)} "
                        }
                        textOptions += "${
                            items[position].itemDetailsModel?.additions?.get(i)?.localizedName?.getName()
                        }${if (i != (items[position].itemDetailsModel?.additions?.size ?: 1) - 1) ", " else ""}"

                    }
                }

                if (!items[position].itemDetailsModel?.removes.isNullOrEmpty()) {
                    holder.tvOptions.visibility = View.VISIBLE
                    if (textOptions.isNotEmpty()) textOptions += " \n"
                    for (i in items[position].itemDetailsModel?.removes?.indices!!) {
                        if (i == 0) {
                            textOptions += "${mContext.getString(R.string.without)} "
                        }
                        textOptions += "${
                            items[position].itemDetailsModel?.removes?.get(i)?.localizedName?.getName()
                        }${if (i != (items[position].itemDetailsModel?.removes?.size ?: 1) - 1) ", " else ""}"

                    }

                }
                val note =
                    if (!items[position].note.isNullOrEmpty()) "\n ${mContext.getString(R.string.notes)}: ${items[position].note}" else ""
                if (note.isNotEmpty()) holder.tvOptions.visibility = View.VISIBLE
                holder.tvOptions.text = textOptions.plus(note)
            }
        }


        if (orderType == OrderType.MERCHANT) {
            holder.tvQuantity.visibility = View.GONE
        }

        holder.ivOrderImage.setOnClickListener {
            mContext.startActivity(
                Intent(mContext, PhotoViewActivity::class.java).putExtra(PHOTO_URL, imageUrl)
            )
        }

        holder.itemView.setOnClickListener {
            if (mListener == null) return@setOnClickListener

            mListener!!.onOrderDetailsItemClick(position)
        }

        if (position == items.size - 1) {
            holder.seperator.visibility = View.GONE
        }
    }


    override fun getItemCount(): Int {
        return items.size
    }

    inner class ViewHolder(binding: OrderDetailsItemBinding) :
        androidx.recyclerview.widget.RecyclerView.ViewHolder(binding.root) {
        val tvQuantity: TextView = binding.tvQuantity
        val tvOptions: TextView = binding.tvOptions
        val tvDetails: TextView = binding.tvDetails
        val ivOrderImage: ImageView = binding.ivOrderImage
        val seperator: View = binding.seperator
    }

    interface OnItemClickListener {
        fun onOrderDetailsItemClick(pos: Int)
    }
}
