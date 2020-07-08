package com.mnasat.nashmi.courier.ui.activity.photoviewer

import android.os.Bundle
import com.bumptech.glide.Glide
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
import com.mnasat.nashmi.courier.utilis.PHOTO_URL
import com.mnasat.nashmi.courier.utilis.orderingURL
import com.mnasat.nashmi.courier.utilis.setImage
import kotlinx.android.synthetic.main.fragment_photo_view.*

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
