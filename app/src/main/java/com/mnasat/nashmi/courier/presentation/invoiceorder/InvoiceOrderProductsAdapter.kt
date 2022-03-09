package com.mnasat.nashmi.courier.presentation.invoiceorder


import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import base.shgardi.basestructure.image_url.imageCatalogUrl
import base.shgardi.basestructure.image_url.imageOrderingURL
import com.mnasat.nashmi.courier.R
import base.shgardi.basestructure.NetworkConstants
import com.bumptech.glide.Glide
import com.mnasat.nashmi.courier.presentation.models.Item
import com.mnasat.nashmi.courier.presentation.models.OrderType
import com.mnasat.nashmi.courier.presentation.photoviewer.PhotoViewActivity
import com.mnasat.nashmi.courier.presentation.utiles.PHOTO_URL
import com.mnasat.nashmi.courier.presentation.utiles.extentions.isHasDecimal
import com.squareup.picasso.Picasso
import kotlinx.android.synthetic.main.order_list_item.view.*
import java.util.*

/**
 * Created by shehab on 1/29/2018.
 */

class InvoiceOrderProductsAdapter(
    var items: ArrayList<Item>,
    var mContext: Context,
    /*  internal var mListener: OnItemClickListener? = null,*/
    val orderType: Int = OrderType.NORMAL
) : androidx.recyclerview.widget.RecyclerView.Adapter<InvoiceOrderProductsAdapter.ViewHolder>() {

    companion object {
        val TAG = InvoiceOrderProductsAdapter::class.simpleName
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
//        val v = LayoutInflater.from(parent.context).inflate(R.layout.order_details_item, parent, false)
        val v = LayoutInflater.from(parent.context).inflate(R.layout.order_list_item, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val item = items[position]

        if (!item.itemDetail.isNullOrEmpty() && orderType == OrderType.FOOD) {
            if (!item.itemDetailsModel?.itemDetails.isNullOrEmpty()) {

                val note =
                    if (!item.note.isNullOrEmpty()) "\n ${mContext.getString(R.string.notes)}: ${item.note}" else ""

                holder.tvOptions.visibility = View.VISIBLE
                holder.tvOptions.text =
                    item.itemDetailsModel?.itemDetails?.plus(note)
            } else {
                var textOptions = ""

                if (!item.itemDetailsModel?.additions.isNullOrEmpty()) {
                    holder.tvOptions.visibility = View.VISIBLE
                    for (i in item.itemDetailsModel?.additions?.indices!!) {
                        if (i == 0) {
                            textOptions = "${mContext.getString(R.string.add)} "
                        }
                        textOptions += "${
                            item.itemDetailsModel?.additions?.get(i)?.localizedName
                                ?.getName()
                        }${if (i != (item.itemDetailsModel?.additions?.size ?: 1) - 1) ", " else ""}"

                    }
                }

                if (!item.itemDetailsModel?.removes.isNullOrEmpty()) {
                    holder.tvOptions.visibility = View.VISIBLE
                    if (textOptions.isNotEmpty())
                        textOptions += " \n"
                    for (i in item.itemDetailsModel?.removes?.indices!!) {
                        if (i == 0) {
                            textOptions += "${mContext.getString(R.string.without)} "
                        }
                        textOptions += "${
                            item.itemDetailsModel?.removes?.get(i)?.localizedName
                                ?.getName()
                        }${if (i != (item.itemDetailsModel?.removes?.size ?: 1) - 1) ", " else ""}"

                    }

                }
                val note =
                    if (!item.note.isNullOrEmpty()) "\n ${mContext.getString(R.string.notes)}: ${item.note}" else ""
                if (note.isNotEmpty()) holder.tvOptions.visibility = View.VISIBLE
                holder.tvOptions.text = textOptions.plus(note)
            }
        }

        holder.tvDetails.text =
            if ((!item.itemDetailsModel?.getName().isNullOrEmpty()) && orderType == OrderType.FOOD)
                item.itemDetailsModel?.getName() else item.name

        holder.tvQuantity.text = items[position].quantity.toString()
        val imageUrl = if (item.imageUrl?.contains("OrderItemsImages") == true)
            imageOrderingURL + item.imageUrl
//        else if (items[position].imageUrl?.contains("ProductImages") == true)
//            imageCatalogUrl + items[position].imageUrl
        else
           imageCatalogUrl + item.imageUrl

//        if (!imageUrl.isNullOrBlank())
//            Glide.with(mContext).load(imageUrl).into(holder.ivOrderImage)
        if (!item.imageUrl.isNullOrEmpty())
            Glide.with(mContext).load(imageUrl).into(holder.ivOrderImage)

        if (orderType == OrderType.MERCHANT) {
            holder.tvQuantity.visibility = View.GONE
        }

//        holder.ivOrderImage.setOnClickListener {
//            mContext.startActivity(
//                Intent(mContext, PhotoViewActivity::class.java)
//                    .putExtra(PHOTO_URL, imageUrl)
//            )
//        }

        //disabling the imagePreviewing if the endPoint is null
//        if (imageUrl.isNullOrEmpty()) {
//            holder.ivOrderImage.setOnClickListener(null)
//        }

        holder.itemView.setOnClickListener {
            /*  if (mListener == null)
                  return@setOnClickListener
              mListener!!.onOrderDetailsItemClick(position)*/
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

    inner class ViewHolder(itemView: View) :
        androidx.recyclerview.widget.RecyclerView.ViewHolder(itemView) {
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
