package com.mnasat.nashmi.courier.ui.fragment.home

import android.content.Context
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.navigation.Navigation
import com.bumptech.glide.Glide
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.Store

class StoresListAdapter(stores: List<Store>, context: Context) : androidx.recyclerview.widget.RecyclerView.Adapter<StoresListAdapter.ViewHolder>() {

    private val stores = stores
    private val context = context


    override fun onCreateViewHolder(viewGroup: ViewGroup, i: Int): ViewHolder {
        val v = LayoutInflater.from(viewGroup.context)
                .inflate(R.layout.stores_list_item, viewGroup, false)
        return ViewHolder(v)
    }


    override fun onBindViewHolder(viewHolder: StoresListAdapter.ViewHolder, i: Int) {
        viewHolder.tvStoreName.text = stores[i].name
        viewHolder.tvStoreDistance.text = stores[i].distanceToUser.toString()
        Glide.with(context).load(stores[i].categoryIconURL).into(viewHolder.ivStoreLogo)
        //Glide.with(context).load(stores[i].imageURL).into(viewHolder.ivStoreImage)


        //display offer if found
        if (stores[i].offer.isNullOrEmpty()) {
            viewHolder.tvStoreOffer.visibility = View.INVISIBLE
        } else {
            viewHolder.tvStoreOffer.text = stores[i].offer
        }

    }

    override fun getItemCount(): Int {
        return stores.size
    }

    inner class ViewHolder(itemView: View) : androidx.recyclerview.widget.RecyclerView.ViewHolder(itemView) {

        var ivStoreLogo: ImageView = itemView.findViewById(R.id.iv_store_logo)
        var ivStoreImage: ImageView = itemView.findViewById(R.id.iv_store_image)
        var tvStoreName: TextView = itemView.findViewById(R.id.tv_store_name)
        var tvStoreDistance: TextView = itemView.findViewById(R.id.tv_distance_afar)
        var tvStoreOffer: TextView = itemView.findViewById(R.id.tv_store_offer)

        init {
            itemView.setOnClickListener { view: View ->
//                Navigation.findNavController(view).navigate(R.id.action_homeFragment_to_newOrderFragment)
            }

        }
    }

}