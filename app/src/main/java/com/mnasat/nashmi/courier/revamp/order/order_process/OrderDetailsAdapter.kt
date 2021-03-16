package com.mnasat.nashmi.courier.revamp.order.order_process


import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.OrderType
import com.mnasat.nashmi.courier.repo.repo.NetworkConstants
import com.mnasat.nashmi.courier.revamp.order.OrderItemModel
import com.mnasat.nashmi.courier.ui.activity.photoviewer.PhotoViewActivity
import com.mnasat.nashmi.courier.utilis.PHOTO_URL
import com.mnasat.nashmi.courier.utilis.catalogURL
import com.mnasat.nashmi.courier.utilis.orderingURL
import com.squareup.picasso.Picasso
import kotlinx.android.synthetic.main.order_details_item.view.*
import java.util.*

/**
 * Created by shehab on 1/29/2018.
 */
val orderItemsImageBaseUrl = NetworkConstants.getBaseUrl() + "ordering/"

class OrderDetailsAdapter(var items: ArrayList<OrderItemModel>,
                          var mContext: Context,
                          internal var mListener: OnItemClickListener? = null,
                          val orderType: Int = OrderType.NORMAL) : androidx.recyclerview.widget.RecyclerView.Adapter<OrderDetailsAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context)
                .inflate(R.layout.order_details_item, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.tvQuantity.text = items[position].quantity.toString()


        holder.tvDetails.text = if ((!items[position].itemDetailsModel?.getName().isNullOrEmpty()) && orderType == OrderType.FOOD)
            items[position].itemDetailsModel?.getName() else items[position].name


        val imageUrl = if (items[position].imageUrl?.contains("OrderItemsImages") == true)
            orderingURL + items[position].imageUrl
        else if (items[position].imageUrl?.contains("ProductImages") == true)
            catalogURL + items[position].imageUrl
        else
            items[position].imageUrl

        if (!items[position].imageUrl.isNullOrEmpty()) {
            Picasso.get().load(imageUrl).into(holder.ivOrderImage)
        }

        /*
          //determine base url to concatenate on it
          val baseURL = when {
              orderType == OrderType.MERCHANT -> {
                  identityURL
              }
              (orderType in OrderType.GROCERY..OrderType.PHARMACY && items[position].isFromCatalog == true) -> {
                  catalogURL
              }
              else -> orderingURL
          }

          val photoURL = baseURL + items[position].imageUrl
          Glide.with(mContext).load(photoURL).into(holder.ivOrderImage)
  */


        if (!items[position].itemDetail.isNullOrEmpty() && orderType == OrderType.FOOD) {
            if (!items[position].itemDetailsModel?.itemDetails.isNullOrEmpty()) {

                val note =
                        if (!items[position].note.isNullOrEmpty()) "\n ${mContext.getString(R.string.notes)}: ${items[position].note}" else ""

                holder.tvOptions.visibility = View.VISIBLE
                holder.tvOptions.text =
                        items[position].itemDetailsModel?.itemDetails?.plus(note)
            } else {
                var textOptions = ""

                if (!items[position].itemDetailsModel?.additions.isNullOrEmpty()) {
                    holder.tvOptions.visibility = View.VISIBLE
                    for (i in items[position].itemDetailsModel?.additions?.indices!!) {
                        if (i == 0) {
                            textOptions = "${mContext.getString(R.string.add)} "
                        }
                        textOptions += "${items[position].itemDetailsModel?.additions?.get(i)?.localizedName
                                ?.getName()}${if (i != (items[position].itemDetailsModel?.additions?.size ?: 1) - 1) ", " else ""}"

                    }
                }

                if (!items[position].itemDetailsModel?.removes.isNullOrEmpty()) {
                    holder.tvOptions.visibility = View.VISIBLE
                    if (textOptions.isNotEmpty())
                        textOptions += " \n"
                    for (i in items[position].itemDetailsModel?.removes?.indices!!) {
                        if (i == 0) {
                            textOptions += "${mContext.getString(R.string.without)} "
                        }
                        textOptions += "${items[position].itemDetailsModel?.removes?.get(i)?.localizedName
                                ?.getName()}${if (i != (items[position].itemDetailsModel?.removes?.size ?: 1) - 1) ", " else ""}"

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
            mContext.startActivity(Intent(mContext, PhotoViewActivity::class.java)
                    .putExtra(PHOTO_URL, imageUrl))
        }

        holder.itemView.setOnClickListener {
            if (mListener == null)
                return@setOnClickListener

            mListener!!.onOrderDetailsItemClick(position)
        }
    }


    override fun getItemCount(): Int {
        return items.size
    }

    inner class ViewHolder(itemView: View) : androidx.recyclerview.widget.RecyclerView.ViewHolder(itemView) {
        val tvQuantity: TextView = itemView.tvQuantity
        val tvOptions: TextView = itemView.tvOptions
        val tvDetails: TextView = itemView.tvDetails
        val ivOrderImage: ImageView = itemView.ivOrderImage
    }

    interface OnItemClickListener {
        fun onOrderDetailsItemClick(pos: Int)
    }
}
