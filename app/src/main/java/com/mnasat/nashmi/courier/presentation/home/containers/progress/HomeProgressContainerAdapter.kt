package com.mnasat.nashmi.courier.presentation.home.containers.progress

import android.annotation.SuppressLint
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.mnasat.nashmi.courier.presentation.finance.MainRewardFragment
import com.mnasat.nashmi.courier.presentation.premiumProgram.fragment.PremiumProgressFragment

class HomeProgressContainerAdapter(
    fragment: Fragment,
    private val list: MutableList<ProgressTypeEnum> = mutableListOf()
) : FragmentStateAdapter(fragment) {

    override fun getItemCount(): Int {
        return list.size
    }

    override fun createFragment(position: Int): Fragment {
        return when (list[position]) {
            ProgressTypeEnum.REWARD -> MainRewardFragment()
            ProgressTypeEnum.PREMIUM -> PremiumProgressFragment()
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    fun updateList(updatedList: List<ProgressTypeEnum>) {
        list.clear()
        list.addAll(updatedList)
        notifyDataSetChanged()
    }

    override fun getItemId(position: Int): Long {
        return list[position].id
    }

    override fun containsItem(itemId: Long): Boolean = list.any { it.id == itemId }
}