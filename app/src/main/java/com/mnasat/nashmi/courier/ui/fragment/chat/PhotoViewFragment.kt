package com.mnasat.nashmi.courier.ui.fragment.chat

import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.bumptech.glide.Glide
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.utilis.PHOTO_URL
import com.mnasat.nashmi.courier.utilis.orderingURL
import kotlinx.android.synthetic.main.fragment_photo_view.*


class PhotoViewFragment : Fragment() {

    private var listener: OnPhotoViewFragmentInteractionListener? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {

        return inflater.inflate(R.layout.fragment_photo_view, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val imgPath = arguments!!.getString(PHOTO_URL)
        val imgURL = orderingURL + imgPath

        Glide.with(context!!).load(imgURL).into(photo_view_fragment)
        photo_view_fragment.isZoomable = true
        photo_view_fragment.setOnOutsidePhotoTapListener {
            listener?.onPhotoViewFragmentInteraction()

        }
        ib_back_photo_view.setOnClickListener {
            listener?.onPhotoViewFragmentInteraction()
        }
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is OnPhotoViewFragmentInteractionListener) {
            listener = context
        } else {
            throw RuntimeException(context.toString() + " must implement OnFragmentInteractionListener")
        }
    }

    override fun onDetach() {
        super.onDetach()
        listener = null
    }

    interface OnPhotoViewFragmentInteractionListener {
        fun onPhotoViewFragmentInteraction()
    }

}
