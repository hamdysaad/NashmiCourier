package com.shgardi.intro.presentation

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

class IntroAdapter(
    fragmentActivity: FragmentActivity,
    private val itemList: List<IntroUiState.IntroItemsUiState>
) : FragmentStateAdapter(fragmentActivity) {

    override fun getItemCount(): Int {
        return itemList.size
    }

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> IntroFragment.newInstance(itemList[0])
            1 -> IntroFragment.newInstance(itemList[1])
            2 -> IntroFragment.newInstance(itemList[2])
            3 -> IntroFragment.newInstance(itemList[3])
            4 -> IntroFragment.newInstance(itemList[4])
            5 -> IntroFragment.newInstance(itemList[5])
            else -> IntroFragment.newInstance(itemList[5])
        }
    }
}