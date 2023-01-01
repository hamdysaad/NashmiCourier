package base.shgardi.basestructure.presentation.reviews

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import base.shgardi.basestructure.R
import base.shgardi.basestructure.app_base.AppBaseActivity
import base.shgardi.basestructure.data.identity.UserType
import base.shgardi.basestructure.databinding.ActivityContainerBinding
import base.shgardi.basestructure.presentation.reviews.courier.CourierReviewsFragment
import base.shgardi.basestructure.presentation.reviews.user.UserReviewsFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class UserReviewsActivity : AppBaseActivity<ActivityContainerBinding>() {

    override val layoutRes: Int
        get() = R.layout.activity_container

    override fun initUI(savedInstanceState: Bundle?) {
        if (intent.getIntExtra(USER_TYPE_TAG, UserType.DRIVER.typeId) == UserType.USER.typeId)
            navigateToFragment(UserReviewsFragment.newInstance(), UserReviewsFragment.TAG)
        else navigateToFragment(CourierReviewsFragment.newInstance(), CourierReviewsFragment.TAG)
    }

    private fun navigateToFragment(fragment: Fragment, tag: String) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.activityContainer, fragment)
            .addToBackStack(tag)
            .commit()
    }

    companion object {

        private const val USER_TYPE_TAG = "userType"

        fun start(context: Context, userType: Int = UserType.DRIVER.typeId) {
            context.startActivity(
                Intent(
                    context, UserReviewsActivity::class.java
                ).apply {
                    putExtra(USER_TYPE_TAG, userType)
                }
            )
        }
    }
}