package base.shgardi.basestructure.presentation.authentication.completeprofile.courier.step1.regionsdialog

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import base.shgardi.basestructure.data.identity.models.responses.courierrelated.Region
import base.shgardi.basestructure.databinding.ItemFinalRegionsBinding

class AreasAdapter(private val mItems: List<Region>, private val callback: ((Region) -> Unit)) :
    RecyclerView.Adapter<AreasAdapter.RegionsViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RegionsViewHolder {
        return RegionsViewHolder(
            ItemFinalRegionsBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return mItems.size
    }

    override fun onBindViewHolder(holder: RegionsViewHolder, position: Int) {
        val item = mItems[position]
        holder.itemBinding.tvRegionName.text = item.name
        holder.itemView.setOnClickListener {
            callback.invoke(item)
        }
    }

    inner class RegionsViewHolder(val itemBinding: ItemFinalRegionsBinding) :
        RecyclerView.ViewHolder(itemBinding.root)
}