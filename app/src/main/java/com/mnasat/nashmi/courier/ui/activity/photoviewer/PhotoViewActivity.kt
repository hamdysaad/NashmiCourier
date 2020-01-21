package com.mnasat.nashmi.courier.ui.activity.photoviewer

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.bumptech.glide.Glide
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
import com.mnasat.nashmi.courier.utilis.PHOTO_URL
import com.mnasat.nashmi.courier.utilis.orderingURL
import kotlinx.android.synthetic.main.fragment_photo_view.*

class PhotoViewActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.fragment_photo_view)


        val imagePathIntent = intent
        if (imagePathIntent != null) {
            val imgPath = imagePathIntent.getStringExtra(PHOTO_URL)
            val imgURL = orderingURL + imgPath
            Glide.with(this).load(imgURL).into(photo_view_fragment)
        }
        photo_view_fragment.isZoomable = true
        photo_view_fragment.setOnOutsidePhotoTapListener {
            finish()
        }
        ib_back_photo_view.setOnClickListener {
            finish()
        }
    }
}
