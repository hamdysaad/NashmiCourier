package com.mnasat.nashmi.courier.adapters


import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import com.bumptech.glide.Glide
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.OrderType
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Item
import com.mnasat.nashmi.courier.repo.repo.NetworkConstants
import com.mnasat.nashmi.courier.ui.activity.photoviewer.PhotoViewActivity
import com.mnasat.nashmi.courier.utilis.PHOTO_URL
import com.mnasat.nashmi.courier.utilis.catalogURL
import com.mnasat.nashmi.courier.utilis.identityURL
import com.mnasat.nashmi.courier.utilis.orderingURL
import com.squareup.picasso.Picasso
import kotlinx.android.synthetic.main.order_list_item.view.*
import java.util.*

/**
 * Created by shehab on 1/29/2018.
 */
val orderItemsImageBaseUrl = NetworkConstants.getBaseUrl() + "ordering/"

class OrderDetailsAdapter(var items: ArrayList<Item>,
                          var mContext: Context,
                          internal var mListener: OnItemClickListener? = null,
                          val orderType: Int = OrderType.NORMAL) : androidx.recyclerview.widget.RecyclerView.Adapter<OrderDetailsAdapter.ViewHolder>() {

    companion object {
        val TAG = OrderDetailsAdapter::class.simpleName
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
//        val v = LayoutInflater.from(parent.context).inflate(R.layout.order_details_item, parent, false)
        val v = LayoutInflater.from(parent.context).inflate(R.layout.order_list_item, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        if (!items[position].itemDetail.isNullOrEmpty()) {
            if (!items[position].itemDetailsModel?.productRemoves.isNullOrEmpty()) {
                holder.tvOptions.visibility = View.VISIBLE
                items[position].itemDetailsModel?.productRemoves?.forEach {

                    holder.tvOptions.text = "${if (holder.tvOptions.text.toString().isNullOrEmpty()) "" else "\n"} ${mContext.getString(R.string.without)} ${it.name}"
                }

            }
            if (!items[position].itemDetailsModel?.productAdditions.isNullOrEmpty()) {
                items[position].itemDetailsModel?.productAdditions?.forEach {
                    holder.tvOptions.text = "${if (holder.tvOptions.text.toString().isNullOrEmpty()) "" else "\n"} ${mContext.getString(R.string.add)} ${it.name}"
                }

            }

            if (!items[position].itemDetailsModel?.itemDetails.isNullOrEmpty()) {
                holder.separator.visibility = View.VISIBLE
                holder.tvExtraDetails.visibility = View.VISIBLE
                holder.tvExtraDetails.text = items[position].itemDetailsModel?.itemDetails

            }

        }

        holder.tvQuantity.text = items[position].quantity.toString()

        holder.tvDetails.text = items[position].name

        if (items[position].imageUrl != null && items[position].imageUrl.isNotEmpty()) {
            Picasso.get().load(orderItemsImageBaseUrl + items[position].imageUrl).into(holder.ivOrderImage)
        }

        //determine base url to concatenate on it
        val baseURL = when {
            orderType == OrderType.MERCHANT -> {
                identityURL
            }
            (orderType in OrderType.GROCERY..OrderType.PHARMACY
                    && items[position].fromCatalog != null &&
                    items[position].fromCatalog) -> {
                catalogURL
            }
            else -> orderingURL
        }

        val imageEndPoint: String? = items[position].imageUrl
        val photoURL: String? = baseURL + imageEndPoint
//        Log.e(TAG, "imageEndPoint: ${imageEndPoint}" )

        Glide.with(mContext).load(photoURL)
//                .placeholder(R.drawable.placeholder_order_image)
                .into(holder.ivOrderImage)

        if (orderType == OrderType.MERCHANT) {
            holder.tvQuantity.visibility = View.GONE
        }

        holder.ivOrderImage.setOnClickListener {
            mContext.startActivity(Intent(mContext, PhotoViewActivity::class.java)
                    .putExtra(PHOTO_URL, photoURL))
        }

        //disabling the imagePreviewing if the endPoint is null
        if (imageEndPoint.isNullOrEmpty()) {
            holder.ivOrderImage.setOnClickListener(null)
        }

        holder.itemView.setOnClickListener {
            if (mListener == null)
                return@setOnClickListener
            mListener!!.onOrderDetailsItemClick(position)
        }

        //checking if the pos == the last recyclerView item
        //for the main and extra oder recyclerViews
        if (position == items.size - 1) {
            holder.view_bottom_separator.visibility = View.GONE
        }

    }

    override fun getItemCount(): Int {
        return items.size
    }

    inner class ViewHolder(itemView: View) : androidx.recyclerview.widget.RecyclerView.ViewHolder(itemView) {
        val tvQuantity: TextView = itemView.tv_quantity
        val tvOptions: TextView = itemView.tvOptions
        val tvExtraDetails: TextView = itemView.tvExtraDetails
        val separator: View = itemView.view7
        val tvDetails: TextView = itemView.txtOrderName
        val ivOrderImage: ImageView = itemView.iv_order_image
        val view_bottom_separator: View = itemView.view_bottom_separator
    }

    interface OnItemClickListener {
        fun onOrderDetailsItemClick(pos: Int)
    }
}
