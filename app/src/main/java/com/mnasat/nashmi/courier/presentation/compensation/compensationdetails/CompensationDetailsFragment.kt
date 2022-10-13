package com.mnasat.nashmi.courier.presentation.compensation.compensationdetails


import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.activity.addCallback
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import base.shgardi.basestructure.image_url.imageComplaintUrl
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.base.BaseFragment
import com.mnasat.nashmi.courier.presentation.compensation.CompensationActivity
import com.mnasat.nashmi.courier.presentation.compensation.addCompensation.CompensationQuestionAdapter
import com.mnasat.nashmi.courier.presentation.models.CompensationItem
import com.mnasat.nashmi.courier.presentation.models.CompensationStatus
import com.mnasat.nashmi.courier.presentation.models.CompensationType
import com.mnasat.nashmi.courier.presentation.models.ImageType
import com.mnasat.nashmi.courier.presentation.utiles.ARG_COMPENSATION_ID
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils.toTimeDate
import com.mnasat.nashmi.courier.presentation.utiles.setImage
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.android.synthetic.main.fragment_compensation_details.*
import kotlinx.android.synthetic.main.layout_compensation_attached_images.*
import kotlinx.android.synthetic.main.layout_compensation_attached_notes.*
import kotlinx.android.synthetic.main.layout_compensation_questions.*
import kotlinx.android.synthetic.main.layout_compensation_select_image.*
import kotlinx.android.synthetic.main.layout_header_compensation.*
import java.util.*

@AndroidEntryPoint
class CompensationDetailsFragment : BaseFragment(),
    CompensationQuestionAdapter.OnAnswerChangedListener {
    val model by viewModels<CompensationDetailsViewModel>()

    private var compensation = CompensationItem()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_compensation_details, container, false)
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        ivNewCompensation.visibility = View.GONE

        if (Locale.getDefault().language == "ar") {
            ivBackCompensation.rotationY = 180f
        }

        requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressed = {
            (activity as CompensationActivity).navController!!.popBackStack()
            (activity as CompensationActivity).navController!!.navigate(R.id.compensationListFragment)

        })

        ivBackCompensation.setOnClickListener {
            activity!!.onBackPressed()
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
            arguments!!.getString(ARG_COMPENSATION_ID)!!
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
            include_compensation_attached_notes.visibility = View.VISIBLE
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
                        activity!!,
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
                        activity!!,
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
        include_compensation_attached_image.visibility = View.VISIBLE

        if (compensation.images.isEmpty())
            return

        compensation.images.forEachIndexed { index, compensationImage ->
            if (index == 0) {
                setImage(
                    imageComplaintUrl + compensationImage.imageUrl,
                    uploadOtherImage1,
                    context!!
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
