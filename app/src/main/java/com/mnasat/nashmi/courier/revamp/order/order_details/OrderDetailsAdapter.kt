//package com.mnasat.nashmi.courier.revamp.order.order_details
//
//
//import android.content.Context
//import android.content.Intent
//import android.view.LayoutInflater
//import android.view.View
//import android.view.ViewGroup
//import android.widget.ImageView
//import android.widget.TextView
//import com.bumptech.glide.Glide
//import com.mnasat.nashmi.courier.R
//import com.mnasat.nashmi.courier.presentation.models.OrderType
//import com.mnasat.nashmi.courier.repo.repo.NetworkConstants
//import com.mnasat.nashmi.courier.revamp.order.OrderItemModel
//import com.mnasat.nashmi.courier.presentation.photoviewer.PhotoViewActivity
//import com.mnasat.nashmi.courier.utilis.PHOTO_URL
//import com.mnasat.nashmi.courier.utilis.orderingURL
//import kotlinx.android.synthetic.main.order_details_item.view.*
//import java.util.*
//
///**
// * Created by shehab on 1/29/2018.
// */
//val orderItemsImageBaseUrl = NetworkConstants.getBaseUrl() + "ordering/"
//
//class OrderDetailsAdapter(var items: ArrayList<OrderItemModel>,
//                          var mContext: Context,
//                          internal var mListener: OnItemClickListener? = null,
//                          val orderType: Int = OrderType.NORMAL) : androidx.recyclerview.widget.RecyclerView.Adapter<OrderDetailsAdapter.ViewHolder>() {
//
//    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
//        val v = LayoutInflater.from(parent.context)
//                .inflate(R.layout.order_details_item, parent, false)
//        return ViewHolder(v)
//    }
//
//    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
//        holder.tvQuantity.text = items[position].quantity.toString()
//
//        holder.tvDetails.text = items[position].name
//
//        val imageUrl: String? = if (items[position].imageUrl?.contains("OrderItemsImages") == true)
//            orderingURL + items[position].imageUrl
//        else
//            items[position].imageUrl
//
//        Glide.with(mContext).load(imageUrl ?: return).into(holder.ivOrderImage)
//
//        //determine base url to concatenate on it
//        /*val baseURL = when {
//
//            orderType == OrderType.MERCHANT -> {
//                identityURL
//            }
//
//            (orderType in OrderType.GROCERY..OrderType.PHARMACY && items[position].isFromCatalog != null && items[position].isFromCatalog == true) -> {
//                catalogURL
//            }
//
//            else -> orderingURL
//        }
//
//        val photoURL = baseURL + items[position].imageUrl
//        Glide.with(mContext).load(photoURL).into(holder.ivOrderImage)
//*/
//        if (orderType == OrderType.MERCHANT) {
//            holder.tvQuantity.visibility = View.GONE
//        }
//
//        holder.ivOrderImage.setOnClickListener {
//            mContext.startActivity(Intent(mContext, PhotoViewActivity::class.java)
//                    .putExtra(PHOTO_URL, imageUrl))
//        }
//
//        holder.itemView.setOnClickListener {
//            if (mListener == null)
//                return@setOnClickListener
//
//            mListener!!.onOrderDetailsItemClick(position)
//        }
//    }
//
//
//    override fun getItemCount(): Int {
//        return items.size
//    }
//
//    inner class ViewHolder(itemView: View) : androidx.recyclerview.widget.RecyclerView.ViewHolder(itemView) {
//        val tvQuantity: TextView = itemView.tvQuantity
//        val tvDetails: TextView = itemView.tvDetails
//        val ivOrderImage: ImageView = itemView.ivOrderImage
//    }
//
//    interface OnItemClickListener {
//        fun onOrderDetailsItemClick(pos: Int)
//    }
//}
