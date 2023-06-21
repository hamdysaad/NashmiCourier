package com.mnasat.nashmi.courier.presentation.invoiceorder.running_order_details


import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import com.bumptech.glide.Glide
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.OrderListItemBinding
import com.mnasat.nashmi.courier.presentation.models.OrderItemModel
import com.mnasat.nashmi.courier.presentation.models.OrderType
import com.shgardi.basecore.data.utils.images.imageCatalogUrl
import com.shgardi.basecore.data.utils.images.imageOrderingURL

/**
 * Created by shehab on 1/29/2018.
 */

class InvoiceOrderProductsAdapter(
    var items: ArrayList<OrderItemModel>, var mContext: Context,
    val orderType: Int = OrderType.NORMAL
) : androidx.recyclerview.widget.RecyclerView.Adapter<InvoiceOrderProductsAdapter.ViewHolder>() {

    companion object {
        val TAG = InvoiceOrderProductsAdapter::class.simpleName
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            OrderListItemBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val item = items[position]

        if (!item.itemDetail.isNullOrEmpty() && orderType == OrderType.FOOD) {
            if (!item.itemDetailsModel?.itemDetails.isNullOrEmpty()) {

                val note =
                    if (!item.note.isNullOrEmpty()) "\n ${mContext.getString(R.string.notes)}: ${item.note}" else ""

                holder.tvOptions.visibility = View.VISIBLE
                holder.tvOptions.text = item.itemDetailsModel?.itemDetails?.plus(note)
            } else {
                var textOptions = ""

                if (!item.itemDetailsModel?.additions.isNullOrEmpty()) {
                    holder.tvOptions.visibility = View.VISIBLE
                    for (i in item.itemDetailsModel?.additions?.indices!!) {
                        if (i == 0) {
                            textOptions = "${mContext.getString(R.string.add)} "
                        }
                        textOptions += "${
                            item.itemDetailsModel?.additions?.get(i)?.localizedName?.getName()
                        }${if (i != (item.itemDetailsModel?.additions?.size ?: 1) - 1) ", " else ""}"

                    }
                }

                if (!item.itemDetailsModel?.removes.isNullOrEmpty()) {
                    holder.tvOptions.visibility = View.VISIBLE
                    if (textOptions.isNotEmpty()) textOptions += " \n"
                    for (i in item.itemDetailsModel?.removes?.indices!!) {
                        if (i == 0) {
                            textOptions += "${mContext.getString(R.string.without)} "
                        }
                        textOptions += "${
                            item.itemDetailsModel?.removes?.get(i)?.localizedName?.getName()
                        }${if (i != (item.itemDetailsModel?.removes?.size ?: 1) - 1) ", " else ""}"

                    }

                }
                val note =
                    if (!item.note.isNullOrEmpty()) "\n ${mContext.getString(R.string.notes)}: ${item.note}" else ""
                if (note.isNotEmpty()) holder.tvOptions.visibility = View.VISIBLE
                holder.tvOptions.text = textOptions.plus(note)
            }
        }

        holder.tvDetails.text = if ((!item.itemDetailsModel?.getName()
                .isNullOrEmpty()) && orderType == OrderType.FOOD
        ) item.itemDetailsModel?.getName() else item.name

        holder.tvQuantity.text = items[position].quantity.toString()
        val imageUrl =
            if (item.imageUrl?.contains("OrderItemsImages") == true) imageOrderingURL + item.imageUrl
//        else if (items[position].imageUrl?.contains("ProductImages") == true)
//            imageCatalogUrl + items[position].imageUrl
            else imageCatalogUrl + item.imageUrl

//        if (!imageUrl.isNullOrBlank())
//            Glide.with(mContext).load(imageUrl).into(holder.ivOrderImage)
        if (!item.imageUrl.isNullOrEmpty()) Glide.with(mContext).load(imageUrl)
            .placeholder(R.drawable.placeholder_order_image)
            .into(holder.ivOrderImage)

        if (orderType == OrderType.MERCHANT) {
            holder.tvQuantity.visibility = View.GONE
        }

        if (orderType == OrderType.NORMAL){
            holder.tvOptions.text = item.note
            holder.tvOptions.visibility = View.VISIBLE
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

    inner class ViewHolder(binding: OrderListItemBinding) :
        androidx.recyclerview.widget.RecyclerView.ViewHolder(binding.root) {
        val tvQuantity: TextView = binding.tvQuantity
        val tvOptions: TextView = binding.tvOptions
        val tvExtraDetails: TextView = binding.tvExtraDetails
        val separator: View = binding.view7
        val tvDetails: TextView = binding.txtOrderName
        val ivOrderImage: ImageView = binding.ivOrderImage
        val view_bottom_separator: View = binding.viewBottomSeparator
    }

    interface OnItemClickListener {
        fun onOrderDetailsItemClick(pos: Int)
    }
}
