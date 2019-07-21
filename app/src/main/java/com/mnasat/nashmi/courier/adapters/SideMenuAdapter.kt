package com.mnasat.nashmi.courier.adapters
import android.content.Context
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import com.mnasat.nashmi.courier.R

import com.mnasat.nashmi.courier.model.side_menu.MenuModel
import kotlinx.android.synthetic.main.menu_list_item.view.*

import java.util.ArrayList


class SideMenuAdapter(var context: Context,var mList: ArrayList<MenuModel>,var layout: Int, var itemCallback: MenuItemCallback) : androidx.recyclerview.widget.RecyclerView.Adapter<SideMenuAdapter.SideMenuViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SideMenuViewHolder {
        val layoutView = LayoutInflater.from(parent.context).inflate(layout, null)
        return SideMenuViewHolder(layoutView)
    }

    override fun onBindViewHolder(holder: SideMenuViewHolder, position: Int) {
        val item = mList[position]
        if (item.isSelected) {
            holder.itemLayout.setBackgroundColor(ContextCompat.getColor(context, R.color.platinum))
        } else {
            holder.itemLayout.setBackgroundColor(ContextCompat.getColor(context, R.color.white))
        }

        holder.menuTitle.text = mList[position].itemName
        holder.txtMoney.text = mList[position].itemWallet
        holder.menuIcon.setImageResource(mList[position].itemIcon)
        holder.itemLayout.setOnClickListener { itemCallback.menuItemClicked(position) }
    }

    override fun getItemCount(): Int {
        return mList.size
    }

    interface MenuItemCallback {
        fun menuItemClicked(position: Int)
    }

    inner class SideMenuViewHolder(itemView: View) : androidx.recyclerview.widget.RecyclerView.ViewHolder(itemView) {

        val menuTitle: TextView = itemView.txt_menu_item
        val txtMoney: TextView = itemView.txtMoney
        val menuIcon: ImageView = itemView.img_menu_icon
        val itemLayout: RelativeLayout = itemView.itemLayout

    }

}
