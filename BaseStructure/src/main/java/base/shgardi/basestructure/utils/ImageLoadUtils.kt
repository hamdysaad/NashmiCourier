package base.shgardi.basestructure.utils

import android.content.Context
import android.graphics.drawable.Drawable
import android.os.Handler
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.databinding.DataBindingUtil
import base.shgardi.basestructure.R
import base.shgardi.basestructure.databinding.LayoutLoadingDialogDefaultBinding
import base.shgardi.basestructure.localization.LocaleHelper
import com.bumptech.glide.Glide
import com.bumptech.glide.Priority
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.RequestOptions
import com.bumptech.glide.request.target.Target
import timber.log.Timber

object ImageLoadUtils {


    fun loadImage(
        context : Context,
        imageView: ImageView,
        error: Drawable? = null,
        isProgress: Boolean = true,
        placeholder: Drawable? = null,
        imageUrl: String?
    ) {


        Timber.e("iamge url $imageUrl")

        val parent = imageView.parent as ViewGroup
        var loadingBinding: LayoutLoadingDialogDefaultBinding? = null

        try {


            if (isProgress) {

                loadingBinding =
                    DataBindingUtil.inflate<LayoutLoadingDialogDefaultBinding>(
                        LayoutInflater.from(context),
                        R.layout.layout_loading_dialog_default,
                        parent,
                        false
                    ).apply {

                        root.also {
                            it.layoutDirection = if(LocaleHelper.isArabic(context)) View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR
                            it.layoutParams.width = imageView.layoutParams.width
                            it.layoutParams.height = imageView.layoutParams.height
                            it.setPadding(0 ,0 ,0 ,0)
                            it.id = imageView.id
                        }

                        contentLoading.also {
                            it.layoutParams.also {lp ->
                                if(imageView.layoutParams.width <= 120){
                                    lp.width = imageView.layoutParams.width
                                    lp.height = imageView.layoutParams.height
                                }
                            }
//
                        }
                    }


                val layoutParams: ViewGroup.LayoutParams

                //If Parent is ConstraintLayout
                if (parent is ConstraintLayout) {

                    val params = imageView.layoutParams as ConstraintLayout.LayoutParams

                    layoutParams = ConstraintLayout.LayoutParams(
                        ConstraintLayout.LayoutParams.WRAP_CONTENT,
                        ConstraintLayout.LayoutParams.WRAP_CONTENT
                    ).apply {

                        startToStart = params.startToStart
                        startToEnd = params.startToEnd
                        endToEnd = params.endToEnd
                        endToStart = params.endToStart

                        topToTop = params.topToTop
                        topToBottom = params.topToBottom
                        bottomToBottom = params.bottomToBottom
                        bottomToTop = params.bottomToTop

                        topMargin = params.topMargin

                        width = params.width
                        height = params.height
                    }

                } else
                    layoutParams = imageView.layoutParams

                loadingBinding.root.also {
                    it.layoutParams = layoutParams
                }


                if ( loadingBinding.root.parent != null) {
                    ( loadingBinding.root.parent as ViewGroup).removeView( loadingBinding.root) // <- fix
                }

                parent.addView(loadingBinding.root , layoutParams)
            }

            val glideCallback = object : RequestListener<Drawable> {
                override fun onLoadFailed(
                    e: GlideException?,
                    model: Any?,
                    target: Target<Drawable>?,
                    isFirstResource: Boolean
                ): Boolean {

                    Handler().post {

                        if(error != null ) {
                            imageView.setImageDrawable(error)
                            parent.removeView(loadingBinding?.root)
                        }

                    }
                    return false
                }

                override fun onResourceReady(
                    resource: Drawable?,
                    model: Any?,
                    target: Target<Drawable>?,
                    dataSource: DataSource?,
                    isFirstResource: Boolean
                ): Boolean {
                    Handler().post {
                        imageView.setImageDrawable(resource)
                        parent.removeView(loadingBinding?.root)
                    }
                    return true
                }
            }

            val options = RequestOptions()
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .priority(Priority.HIGH)
                .placeholder(placeholder)

            Glide.with(context)
                .load(imageUrl)
                .apply(options)
                .listener(glideCallback)
                .into(imageView)

        }catch (ex : java.lang.Exception){
            ex.printStackTrace()
            if (error != null) {
                imageView.setImageDrawable(error)
                parent.removeView(loadingBinding?.root)
            }
        }
    }
}