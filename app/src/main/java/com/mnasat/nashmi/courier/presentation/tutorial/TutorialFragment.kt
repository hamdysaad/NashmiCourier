package com.mnasat.nashmi.courier.presentation.tutorial


import android.os.Bundle
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentTutorialBinding
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseAFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class TutorialFragment : CourierAppBaseAFragment<FragmentTutorialBinding>(){

    private lateinit var title: String
    private var imageResource = 0

    override val layoutRes: Int
        get() = R.layout.fragment_tutorial

    override fun initUI(savedInstanceState: Bundle?) {
        if (arguments != null) {
            title = requireArguments().getString(ARG_PARAM1)!!
            imageResource = requireArguments().getInt(ARG_PARAM2)
        }
        binding.textHeader.text = title
        binding.imageHeader.setImageResource(imageResource)
    }

    companion object {

        private const val ARG_PARAM1 = "param1"
        private const val ARG_PARAM2 = "param2"

        fun newInstance(
            title: String?,
            imageResource: Int
        ) =
            TutorialFragment().apply {
                val fragment = TutorialFragment()
                val args = Bundle()
                args.putString(ARG_PARAM1, title)
                args.putInt(ARG_PARAM2, imageResource)
                fragment.arguments = args
                return fragment
            }
    }
}
