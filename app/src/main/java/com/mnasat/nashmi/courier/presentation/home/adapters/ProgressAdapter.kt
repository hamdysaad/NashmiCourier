package com.mnasat.nashmi.courier.presentation.home.adapters

import android.util.DisplayMetrics
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ProgressFramelayoutItemBinding
import com.mnasat.nashmi.courier.presentation.finance.MainRewardFragment
import com.mnasat.nashmi.courier.presentation.home.containers.progress.ProgressTypeEnum
import com.mnasat.nashmi.courier.presentation.home.progress.ProgressContainerFragment
import com.mnasat.nashmi.courier.presentation.premiumProgram.fragment.PremiumProgressFragment
import timber.log.Timber

@Deprecated("")
class ProgressAdapter(
    private val progressContainerFragment: ProgressContainerFragment?,
    private var items: List<String>? = emptyList(),
) : RecyclerView.Adapter<ProgressAdapter.ViewHolder>() {

    // holds this device's screen width,
    private var screenWidth = 0

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {

        Timber.e("onCreateViewHolder")
        // get screen width
        val displayMetrics = DisplayMetrics()
        progressContainerFragment?.requireActivity()?.windowManager?.defaultDisplay?.getMetrics(
            displayMetrics
        )
        screenWidth = displayMetrics.widthPixels

        return ViewHolder(
            DataBindingUtil.inflate(
                LayoutInflater.from(parent.context),
                R.layout.progress_framelayout_item,
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int, payloads: MutableList<Any>) {
        bind(holder, position)
    }

    private fun bind(viewHolder: ViewHolder, position: Int) {

        Timber.e("bind pos : $position")


        try {
            val item = items?.get(position)

            viewHolder.binding.apply {

                //Delete Old Fragment
                val fm = progressContainerFragment?.childFragmentManager
                val tag = item
                Timber.e("tag $tag")
                fm?.fragments?.forEach {
                    Timber.e("it , $it")
                }
                val oldFragment = fm?.findFragmentByTag(tag)
                Timber.e("oldFragment $oldFragment")
                if (oldFragment != null) {
                    fm.beginTransaction().remove(oldFragment).commit()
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
                    val itemWidth = screenWidth / 1.14
                    val params =
                        LinearLayout.LayoutParams(
                            itemWidth.toInt(),
                            LinearLayout.LayoutParams.MATCH_PARENT
                        )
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
                    ProgressTypeEnum.PREMIUM.type -> fragment = PremiumProgressFragment()
                    ProgressTypeEnum.REWARD.type -> fragment = MainRewardFragment()
                }

                fragment?.let {
                    fm?.beginTransaction()
                        ?.replace(progressFrameLayout.id, it, it.javaClass.simpleName)
                        ?.commit()
                }
            }
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }

    override fun onBindViewHolder(viewHolder: ViewHolder, position: Int) {
        bind(viewHolder, position)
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
