package com.mnasat.nashmi.courier.clean.presentation.chat

import android.os.Bundle
import com.bumptech.glide.Glide
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentCourierPhotoViewBinding
import com.shgardi.basecore.data.utils.images.setImage
import com.shgardi.basecore.presentation.bases.BaseActivity
import shgardi.order.chat.group.presentation.OpenPhotoViewActivity.Companion.PHOTO_URL

class CourierOpenPhotoViewActivity : BaseActivity<FragmentCourierPhotoViewBinding>() {


    override fun initUI(savedInstanceState: Bundle?) {

        if (intent.hasExtra(PHOTO_URL)) {
            val imgURL = intent?.getStringExtra(PHOTO_URL)
            setImage(imgURL, binding.photoViewActivity, this@CourierOpenPhotoViewActivity)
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
        get() = R.layout.fragment_courier_photo_view
}
