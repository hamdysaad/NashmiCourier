package base.shgardi.basestructure.presentation.rate

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import base.shgardi.basestructure.presentation.rate.rateuser.RateUserFragment

class RatePageAdapter(
    fragment: Fragment,
    private val users: List<UnratedOrderModel.User>
) : FragmentStateAdapter(fragment) {

    override fun getItemCount(): Int = users.size

    override fun createFragment(position: Int): Fragment {
        return RateUserFragment.newInstance(users[position],position)
    }
}