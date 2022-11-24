package com.mnasat.nashmi.courier.presentation.compensation.compensationdetails


import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.addCallback
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import base.shgardi.basestructure.image_url.imageComplaintUrl
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentCompensationDetailsBinding
import com.mnasat.nashmi.courier.databinding.LayoutCompensationAttachedImagesBinding
import com.mnasat.nashmi.courier.databinding.LayoutCompensationAttachedNotesBinding
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseAFragment
import com.mnasat.nashmi.courier.presentation.compensation.CompensationActivity
import com.mnasat.nashmi.courier.presentation.compensation.addCompensation.CompensationQuestionAdapter
import com.mnasat.nashmi.courier.presentation.models.CompensationItem
import com.mnasat.nashmi.courier.presentation.models.CompensationStatus
import com.mnasat.nashmi.courier.presentation.models.CompensationType
import com.mnasat.nashmi.courier.presentation.models.ImageType
import com.mnasat.nashmi.courier.presentation.utiles.ARG_COMPENSATION_ID
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils.toTimeDate
import com.mnasat.nashmi.courier.presentation.utiles.setImage
import com.shgardi.basecore.data.utils.imageComplaintUrl
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.android.synthetic.main.fragment_compensation_details.*
import kotlinx.android.synthetic.main.layout_compensation_attached_images.*
import kotlinx.android.synthetic.main.layout_compensation_attached_notes.*
import kotlinx.android.synthetic.main.layout_compensation_questions.*
import kotlinx.android.synthetic.main.layout_compensation_select_image.*
import kotlinx.android.synthetic.main.layout_header_compensation.*
import java.util.*

@AndroidEntryPoint
class CompensationDetailsFragment : CourierAppBaseAFragment<FragmentCompensationDetailsBinding>(),
    CompensationQuestionAdapter.OnAnswerChangedListener {


    private lateinit var tvCompensationStoreImage: TextView
    private lateinit var tvCompensationInvoiceImage: TextView
    private lateinit var uploadOtherImage3: ImageView
    private lateinit var uploadOtherImage2: ImageView
    private lateinit var uploadOtherImage1: ImageView
    private lateinit var include_compensation_attached_image: LayoutCompensationAttachedImagesBinding
    private lateinit var tvCompensationStatusNoteDetails: TextView
    private lateinit var etNoteCompensationDetails: TextView
    private lateinit var tvDateCompensationDetails: TextView
    private lateinit var include_compensation_attached_notes: LayoutCompensationAttachedNotesBinding
    private lateinit var tvOrderNumberCompensationDetails: TextView
    private lateinit var tvNumberCompensationDetails: TextView
    private lateinit var tvStatusCompensationDetails: TextView
    private lateinit var ivBackCompensation: ImageView
    private lateinit var ivNewCompensation: ImageView
    val model by viewModels<CompensationDetailsViewModel>()

    private var compensation = CompensationItem()

    override val layoutRes: Int
        get() = R.layout.fragment_compensation_details

    override fun initUI(savedInstanceState: Bundle?) {
        ivNewCompensation = binding.headerLayout.ivNewCompensation
        ivBackCompensation = binding.headerLayout.ivBackCompensation
        tvStatusCompensationDetails = binding.tvStatusCompensationDetails
        tvNumberCompensationDetails = binding.tvNumberCompensationDetails
        tvOrderNumberCompensationDetails = binding.tvOrderNumberCompensationDetails
        include_compensation_attached_notes = binding.includeCompensationAttachedNotes
        tvDateCompensationDetails = binding.tvDateCompensationDetails
        etNoteCompensationDetails = include_compensation_attached_notes.etNoteCompensationDetails
        tvCompensationStatusNoteDetails = binding.tvCompensationStatusNoteDetails
        include_compensation_attached_image = binding.includeCompensationAttachedImage
        tvCompensationInvoiceImage = binding.includeSelectedImagesDetails.tvCompensationInvoiceImage
        tvCompensationStoreImage = binding.includeSelectedImagesDetails.tvCompensationStoreImage

        uploadOtherImage1 = include_compensation_attached_image.uploadOtherImage1
        uploadOtherImage2 = include_compensation_attached_image.uploadOtherImage2
        uploadOtherImage3 = include_compensation_attached_image.uploadOtherImage3

        ivNewCompensation.visibility = View.GONE

        if (Locale.getDefault().language == "ar") {
            ivBackCompensation.rotationY = 180f
        }

        requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressed = {
            (activity as CompensationActivity).navController!!.popBackStack()
            (activity as CompensationActivity).navController!!.navigate(R.id.compensationListFragment)

        })

        ivBackCompensation.setOnClickListener {
            activity?.onBackPressed()
        }

        getDetails()

    }

    private fun getDetails() {
        val id = getPassedCompensationID()
        model.getCompensationDetails(id)
        model.compensationLiveData.observe(this, androidx.lifecycle.Observer { compensationItem ->
            compensation = compensationItem
            updateUI(compensation)
        })
    }

    private fun getPassedCompensationID(): String {
        return try {
            arguments?.getString(ARG_COMPENSATION_ID)!!
        } catch (e: Exception) {
            ""
        }
    }

    private fun updateUI(compensation: CompensationItem) {

        tvNumberCompensationDetails.text = getString(R.string.compensation_no)
            .plus(" ").plus(compensation.compensationNumber)

        tvOrderNumberCompensationDetails.text = getString(R.string.order_number)
            .plus(" ").plus(compensation.orderNumber)

        if (compensation.notes.isNotEmpty()) {
            include_compensation_attached_notes.root.visibility = View.VISIBLE
            etNoteCompensationDetails.text = compensation.notes
        }

        tvDateCompensationDetails.text = compensation.date.toTimeDate()

        when (compensation.status) {
            CompensationStatus.ACCEPTED -> {
                tvStatusCompensationDetails.text = getString(R.string.accepted)
                tvStatusCompensationDetails.setBackgroundResource(R.drawable.curved_green_bg)
                tvCompensationStatusNoteDetails.visibility = View.VISIBLE
                tvCompensationStatusNoteDetails.setTextColor(
                    ContextCompat.getColor(
                        requireActivity(),
                        R.color.kelly_green
                    )
                )
                tvCompensationStatusNoteDetails.text =
                    getString(R.string.the_compensation_amount_is).plus(" ")
                        .plus(compensation.amount).plus(" ").plus(getString(R.string.sar))
            }

            CompensationStatus.REJECTED -> {
                tvStatusCompensationDetails.text = getString(R.string.rejected)
                tvStatusCompensationDetails.setBackgroundResource(R.drawable.curved_red_bg)
                tvCompensationStatusNoteDetails.visibility = View.VISIBLE
                tvCompensationStatusNoteDetails.setTextColor(
                    ContextCompat.getColor(
                        requireActivity(),
                        R.color.battleship_grey
                    )
                )
                tvCompensationStatusNoteDetails.text = compensation.rejectedNotes
            }

            CompensationStatus.PENDING, 0 -> {
                tvStatusCompensationDetails.text = getString(R.string.pending)
                tvStatusCompensationDetails.setBackgroundResource(R.drawable.curved_yellow_bg)
                tvCompensationStatusNoteDetails.visibility = View.GONE
            }
        }

        when (compensation.type) {
            CompensationType.ORDER_AMOUNT -> {
                setDefinedImage()
                initQuestionsAdapter()
            }

            CompensationType.DELIVERY_FEE -> {
                setDefinedImage()
                initQuestionsAdapter()

            }

            CompensationType.OTHER -> {
                setOtherImages()
            }

        }
    }

    private fun setOtherImages() {
        include_compensation_attached_image.root.visibility = View.VISIBLE

        if (compensation.images.isEmpty())
            return

        compensation.images.forEachIndexed { index, compensationImage ->
            if (index == 0) {
                setImage(
                    imageComplaintUrl + compensationImage.imageUrl,
                    uploadOtherImage1,
                    context
                )
//                Glide.with(this).load(complaintURL + compensationImage.imageUrl).into(uploadOtherImage1)
            }
            if (index == 1) {
//                Glide.with(this).load(complaintURL + compensationImage.imageUrl).into(uploadOtherImage2)
                setImage(
                    imageComplaintUrl + compensationImage.imageUrl,
                    uploadOtherImage2,
                    context!!
                )

            }
            if (index == 2) {
//                Glide.with(this).load(complaintURL + compensationImage.imageUrl).into(uploadOtherImage3)
                setImage(
                    imageComplaintUrl + compensationImage.imageUrl,
                    uploadOtherImage3,
                    context!!
                )

            }
        }
    }

    private fun setDefinedImage() {
        tvCompensationInvoiceImage.text = getString(R.string.invoice_image)
        tvCompensationStoreImage.text = getString(R.string.store_image)
        tvCompensationOrderImage.text = getString(R.string.order_image)

        includeSelectedImagesDetails.visibility = View.VISIBLE
        compensation.images.forEach { image ->
            setImage(
                imageComplaintUrl + image.imageUrl,
                getImageViewFromImageType(image.id),
                context!!
            )
//            Glide.with(this).load(complaintURL + image.imageUrl)
//                    .into(getImageViewFromImageType(image.id))
        }
    }

    private fun getImageViewFromImageType(type: Int): ImageView {
        return when (type) {
            ImageType.ORDER -> uploadCompensationOrderImage
            ImageType.STORE -> uploadCompensationStoreImage
            ImageType.INVOICE -> uploadCompensationInvoiceImage
            else -> uploadCompensationInvoiceImage
        }
    }


    private fun initQuestionsAdapter() {
        includeQuestionsDetails.visibility = View.VISIBLE
        val layoutManager = LinearLayoutManager(activity)
        val questionsAdapter =
            CompensationQuestionAdapter(compensation.questions, context!!, this, false)
        rvCompensationQuestionsList.layoutManager = layoutManager
        rvCompensationQuestionsList.setHasFixedSize(true)
        rvCompensationQuestionsList.adapter = questionsAdapter
    }

    override fun onAnswerChange(pos: Int, questionId: Int, answer: Boolean) {
    }
}
