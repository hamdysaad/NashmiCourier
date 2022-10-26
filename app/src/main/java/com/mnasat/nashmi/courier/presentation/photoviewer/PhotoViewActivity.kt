package com.mnasat.nashmi.courier.presentation.photoviewer

import android.os.Bundle
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.base.BaseActivity
import com.mnasat.nashmi.courier.presentation.utiles.PHOTO_URL
import com.mnasat.nashmi.courier.presentation.utiles.setImage
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.android.synthetic.main.fragment_photo_view.*

@AndroidEntryPoint
class PhotoViewActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.fragment_photo_view)


        if (intent.hasExtra(PHOTO_URL)){
            val imgURL = intent?.getStringExtra(PHOTO_URL)
            setImage(imgURL,photo_view_activity, this@PhotoViewActivity )
//            Glide.with(this).load(imgURL).into(photo_view_activity)
        }

        photo_view_activity.isZoomable = true
        photo_view_activity.setOnOutsidePhotoTapListener {
            finish()
        }

        ib_back_photo_view.setOnClickListener {
            finish()
        }
    }
}
