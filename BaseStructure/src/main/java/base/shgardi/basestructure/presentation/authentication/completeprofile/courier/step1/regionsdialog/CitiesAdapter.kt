package base.shgardi.basestructure.presentation.authentication.completeprofile.courier.step1.regionsdialog

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import base.shgardi.basestructure.data.identity.models.responses.courierrelated.City
import base.shgardi.basestructure.databinding.ItemFinalRegionsBinding

class CitiesAdapter(private val cities: List<City>, private val callback: ((City) -> Unit)) :
    RecyclerView.Adapter<CitiesAdapter.AreasViewHolder>() {

    inner class AreasViewHolder(val itemBinding: ItemFinalRegionsBinding) :
        RecyclerView.ViewHolder(itemBinding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AreasViewHolder {
        return AreasViewHolder(
            ItemFinalRegionsBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return cities.size
    }

    override fun onBindViewHolder(holder: AreasViewHolder, position: Int) {
        val item = cities[position]
        holder.itemBinding.tvRegionName.text = item.name
        holder.itemView.setOnClickListener {
            callback.invoke(item)
        }
    }

}