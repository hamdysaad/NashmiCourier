package com.mnasat.nashmi.courier.utilis

import android.app.Activity
import android.util.Log
import android.widget.ImageView
import androidx.core.content.ContextCompat
import com.devs.vectorchildfinder.VectorChildFinder
import com.devs.vectorchildfinder.VectorDrawableCompat
import com.mnasat.nashmi.courier.R

object DrawableUtils {


    /**
     * changing the stuff colors the textView and every drawable path by name
     * VectorChildFinder helps to find inner elements of vector drawable
     * like path and group.
     * using implementation 'com.github.devsideal:VectorChildFinder:1.0.0'
     * @Ahmed @hegazy
     * @9/6/2020
     */
    fun findPathByName(activity: Activity,
                       pathName: String,
                       imageView: ImageView): VectorDrawableCompat.VFullPath {
        val vector = VectorChildFinder(activity, R.drawable.ic_pharmacy_item, imageView)
        return vector.findPathByName(pathName)
    }

    fun setVectorColor(activity: Activity, imageView: ImageView, color: Int) {
        val listDrawablePaths: ArrayList<VectorDrawableCompat.VFullPath> = ArrayList()
        activity.let {
            listDrawablePaths.add(findPathByName(activity, "path1", imageView))
            listDrawablePaths.add(findPathByName(activity, "path2", imageView))
            listDrawablePaths.add(findPathByName(activity, "path3", imageView))
            listDrawablePaths.add(findPathByName(activity, "path4", imageView))
            for (path in listDrawablePaths) {
                path.fillColor = ContextCompat.getColor(activity, color)
                Log.e("PATH", path.pathName)
            }
        }

    }


}