package base.shgardi.basestructure.presentation.chat

import android.os.Bundle
import base.shgardi.basestructure.R
import base.shgardi.basestructure.app_base.AppBaseActivity
import base.shgardi.basestructure.app_base.PHOTO_URL
import base.shgardi.basestructure.databinding.FragmentPhotoViewBinding
import base.shgardi.basestructure.utils.setImage
import com.bumptech.glide.Glide
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class OpenPhotoViewActivity : AppBaseActivity<FragmentPhotoViewBinding>() {


    override fun initUI(savedInstanceState: Bundle?) {

        if (intent.hasExtra(PHOTO_URL)) {
            val imgURL = intent?.getStringExtra(PHOTO_URL)
            setImage(imgURL, binding.photoViewActivity, this@OpenPhotoViewActivity)
            Glide.with(this).load(imgURL).into(binding.photoViewActivity)
        }

        if (isBindingInitialized().not()) return

        binding.ibBackPhotoView.setOnClickListener {
            finish()
        }

        binding.photoViewActivity.isZoomable = true
        binding.photoViewActivity.setOnOutsidePhotoTapListener {}
    }

    override val layoutRes: Int
        get() = R.layout.fragment_photo_view
}
