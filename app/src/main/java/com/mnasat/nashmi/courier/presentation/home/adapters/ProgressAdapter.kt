package com.mnasat.nashmi.courier.presentation.home.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import androidx.viewbinding.ViewBinding
import base.shgardi.basestructure.base.BaseActivity
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ProgressFramelayoutItemBinding
import com.mnasat.nashmi.courier.presentation.finance.MainRewardFragment
import com.mnasat.nashmi.courier.presentation.home.progress.ProgressContainerEnum
import com.mnasat.nashmi.courier.presentation.home.progress.ProgressContainerFragment
import com.mnasat.nashmi.courier.presentation.premiumProgram.fragment.PremiumProgressFragment

class ProgressAdapter(
    private val context: ProgressContainerFragment?,
    private var items: List<String>? = emptyList(),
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
        try {
            val item = items?.get(position)
            viewHolder.binding.apply {

                //Delete Old Fragment
                val containerId = progressFrameLayout.id
                val oldFragment =
                    context?.requireActivity()?.supportFragmentManager?.findFragmentById(containerId)

                if (oldFragment != null) {
                    context?.requireActivity()?.supportFragmentManager?.beginTransaction()
                        ?.remove(oldFragment)?.commit()
                }

                val newContainerId: Int = View.generateViewId() // Generate unique container id
                progressFrameLayout.id = newContainerId // Set container id


                if (items?.size!! == 1) {
                    val params = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.MATCH_PARENT
                    )
                    params.marginStart = 26
                    params.marginEnd = 26
                    progressContainer.layoutParams = params
                } else {  // edit width if more than one item
                    val scale = context?.resources?.displayMetrics?.scaledDensity
                    val width = (320 * scale!!).toInt()
                    val params =
                        LinearLayout.LayoutParams(width, LinearLayout.LayoutParams.MATCH_PARENT)
                    params.marginStart = 16
                    //edit margin for first and last item
                    if (position == 0) {
                        params.marginStart = 30
                    } else if (position == items?.size!! - 1) {
                        params.marginEnd = 30
                    }
                    progressContainer.layoutParams = params
                }

                var fragment: Fragment? = null
                when (item) {
                    ProgressContainerEnum.PREMIUM.type -> fragment = PremiumProgressFragment()
                    ProgressContainerEnum.REWARD.type -> fragment = MainRewardFragment()
                }

                fragment?.let { context?.replaceFragment(it, newContainerId, false) }
            }
        }catch (ex : Exception){
            ex.printStackTrace()
        }

    }

    fun setItems(items: List<String>) {
        this.items = items
    }

    override fun getItemCount(): Int {
        return items?.size ?: 0
    }


    class ViewHolder(val binding: ProgressFramelayoutItemBinding) :
        RecyclerView.ViewHolder(binding.root)
}
