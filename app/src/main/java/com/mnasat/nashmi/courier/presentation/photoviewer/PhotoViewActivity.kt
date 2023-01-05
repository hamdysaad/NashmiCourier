package com.mnasat.nashmi.courier.presentation.photoviewer

import android.os.Bundle
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentPhotoViewBinding
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseActivity
import com.mnasat.nashmi.courier.presentation.utiles.PHOTO_URL
import com.mnasat.nashmi.courier.presentation.utiles.setImage
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class PhotoViewActivity : CourierAppBaseActivity<FragmentPhotoViewBinding>() {


    override val layoutRes: Int
        get() = R.layout.fragment_photo_view

    override fun initUI(savedInstanceState: Bundle?) {


        if (intent.hasExtra(PHOTO_URL)){
            val imgURL = intent?.getStringExtra(PHOTO_URL)
            setImage(imgURL,binding.photoViewActivity, this@PhotoViewActivity )
//            Glide.with(this).load(imgURL).into(photo_view_activity)
        }

        binding.photoViewActivity.isZoomable = true
        binding.photoViewActivity.setOnOutsidePhotoTapListener {
            finish()
        }

        binding.ibBackPhotoView.setOnClickListener {
            finish()
        }
    }
}
