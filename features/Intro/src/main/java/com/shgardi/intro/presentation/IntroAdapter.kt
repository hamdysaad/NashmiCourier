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

    val fragments = mutableListOf<Fragment>()

    init {
        itemList.forEach {
            fragments.add(IntroFragment.newInstance(it))
        }
    }

    override fun createFragment(position: Int): Fragment {
        return fragments[position]
    }
}