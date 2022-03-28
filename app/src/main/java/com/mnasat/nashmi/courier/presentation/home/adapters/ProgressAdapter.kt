package com.mnasat.nashmi.courier.presentation.home.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import androidx.viewbinding.ViewBinding
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ProgressFramelayoutItemBinding

class ProgressAdapter(
    private val context: Fragment?,
    private var items: List<Fragment>? = emptyList(),
) : RecyclerView.Adapter<ProgressAdapter.ViewHolder>() {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {


        return ViewHolder(
            DataBindingUtil.inflate(
                LayoutInflater.from(parent.context),
                R.layout.progress_framelayout_item,
                parent,
                false
            )
        )
    }


    override fun onBindViewHolder(viewHolder: ViewHolder, position: Int) {
        val item = items?.get(position)

        viewHolder.binding.apply {
            val newContainerId: Int =
                progressFrameLayout.id + position// Generate unique container id
            try {
                progressFrameLayout.id = newContainerId // Set container id
                if (items?.size!! == 1) {
                    val params = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.MATCH_PARENT
                    )
                    params.marginStart = 16
                    progressContainer.layoutParams = params
                } else {
                    val scale = context?.resources?.displayMetrics?.density
                    val width = (325 * scale!! + 0.5f).toInt()
                    val params =
                        LinearLayout.LayoutParams(width, LinearLayout.LayoutParams.MATCH_PARENT)
                    params.marginStart = 16
                    progressContainer.layoutParams = params
                }

                item?.let {
                    context?.childFragmentManager?.beginTransaction()?.replace(
                        newContainerId,
                        it
                    )?.commit()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun setItems(items: List<Fragment>) {
        this.items = items
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int {
        return items?.size ?: 0
    }

    override fun getItemViewType(position: Int): Int {
        if (position == 0) return R.layout.progress_framelayout_item
        else return R.layout.progress_framelayout_item_2
//        return R.layout.progress_framelayout_item
    }

    class ViewHolder(val binding: ProgressFramelayoutItemBinding) :
        RecyclerView.ViewHolder(binding.root)


}
