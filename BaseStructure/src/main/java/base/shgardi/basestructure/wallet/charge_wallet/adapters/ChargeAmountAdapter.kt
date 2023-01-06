package base.shgardi.basestructure.wallet.charge_wallet.adapters

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import base.shgardi.basestructure.R
import base.shgardi.basestructure.databinding.ItemChargeWalletBinding
import base.shgardi.basestructure.wallet.charge_wallet.ChargeWalletListener

class ChargeAmountAdapter(val chargeWalletListener: ChargeWalletListener) :
    RecyclerView.Adapter<ChargeAmountAdapter.ViewHolder>() {
    private lateinit var context: Context
    var lastSelectedPosition: Int = -1

    private val differCallback = object : DiffUtil.ItemCallback<Int>() {
        override fun areItemsTheSame(
            oldItem: Int,
            newItem: Int
        ): Boolean {
            return oldItem == newItem
        }

        override fun areContentsTheSame(
            oldItem: Int,
            newItem: Int
        ): Boolean {
            return oldItem.toString() == newItem.toString()
        }
    }
    val differ = AsyncListDiffer(this, differCallback)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view =
            LayoutInflater.from(parent.context).inflate(R.layout.item_charge_wallet, parent, false)
        context = parent.context
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, @SuppressLint("RecyclerView") position: Int) {
        val data = differ.currentList[position]
        holder.itemLayoutBinding.tvAmount.setOnClickListener {
            notifyItemChanged(lastSelectedPosition)
            lastSelectedPosition = position
            notifyItemChanged(lastSelectedPosition)
        }
        if (lastSelectedPosition == position)
            holder.updateSelected(data.toFloat())
        else
            holder.updateUnSelected()
        holder.setModel(data)
    }

    override fun getItemCount(): Int {
        return differ.currentList.size
    }

    override fun onViewAttachedToWindow(holder: ViewHolder) {
        super.onViewAttachedToWindow(holder)
        holder.bind()
    }

    override fun onViewDetachedFromWindow(holder: ViewHolder) {
        super.onViewDetachedFromWindow(holder)
        holder.unBind()
    }

    fun clearCheck() {
        lastSelectedPosition = -1
        notifyDataSetChanged()
    }

    fun updateSelectedPosition() {
        lastSelectedPosition = 0
        notifyDataSetChanged()
    }

    inner class ViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {
        lateinit var itemLayoutBinding: ItemChargeWalletBinding

        init {
            bind()
        }

        fun bind() {
            itemLayoutBinding = DataBindingUtil.bind(itemView)!!
        }

        fun unBind() {
            itemLayoutBinding.unbind()
        }

        fun setModel(item: Int) {
            itemLayoutBinding.tvAmount.text =
                item.toString().plus(" ").plus(context.getString(R.string.sar))
        }

        fun updateSelected(selectedAmount: Float) {
            itemLayoutBinding.tvAmount.isChecked = true
            itemLayoutBinding.tvAmount.setTextColor(context.getColor(R.color.white))
            chargeWalletListener.updateSelectValue(selectedAmount)
        }

        fun updateUnSelected() {
            itemLayoutBinding.tvAmount.isChecked = false
            itemLayoutBinding.tvAmount.setTextColor(context.getColor(R.color.black))
        }

    }

}