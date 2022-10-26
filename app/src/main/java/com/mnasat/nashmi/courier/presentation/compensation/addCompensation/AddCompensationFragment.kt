package com.mnasat.nashmi.courier.presentation.compensation.addCompensation


import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.addCallback
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import base.shgardi.basestructure.utils.ImageHandlerSelection
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.base.BaseFragment
import com.mnasat.nashmi.courier.presentation.compensation.CompensationActivity
import com.mnasat.nashmi.courier.presentation.models.*
import com.mnasat.nashmi.courier.presentation.selectorder.SelectOrderDialog
import com.mnasat.nashmi.courier.presentation.compensation.CompensationPolicyDialog
import com.mnasat.nashmi.courier.presentation.compensation.CompensationSentDialog
import com.mnasat.nashmi.courier.presentation.utiles.checkInternet
import com.mnasat.nashmi.courier.presentation.utiles.doToast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.android.synthetic.main.fragment_add_compensation.*
import kotlinx.android.synthetic.main.layout_compensation_attached_images.*
import kotlinx.android.synthetic.main.layout_compensation_questions.*
import kotlinx.android.synthetic.main.layout_compensation_select_image.*
import kotlinx.android.synthetic.main.layout_header_compensation.*
import java.util.*

@AndroidEntryPoint
class AddCompensationFragment : BaseFragment(), CompensationQuestionAdapter.OnAnswerChangedListener, CompensationSentDialog.ClickOkListener {

    private var layoutManager: LinearLayoutManager? = null
    private var questionsAdapter: CompensationQuestionAdapter? = null
    private var questions = ArrayList<Question>()
    private var imageType = ImageType.OTHER
    private var otherImageType = OtherImageType.ONE
    private var compensation = CompensationItem()
    val model by viewModels<AddCompensationViewModel>()

    private var imageHandlerExtraInvoice: ImageHandlerSelection? = null
    private var imageHandlerExtraStore: ImageHandlerSelection? = null
    private var imageHandlerExtraOrder: ImageHandlerSelection? = null


    private var imageHandlerExtra1: ImageHandlerSelection? = null
    private var imageHandlerExtra2: ImageHandlerSelection? = null
    private var imageHandlerExtra3: ImageHandlerSelection? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_add_compensation, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initHeader()

        initTabs()

        initQuestionsAdapter()

        initImageSelection()

        initOtherImageSelection()

        getQuestions()

        initOrderNumberDialog()

    }

    private fun initOrderNumberDialog() {
        LinearSelectCompensationOrderNumber.setOnClickListener {
            if (!checkInternet(requireContext()))
                return@setOnClickListener

            SelectOrderDialog().showDialog(requireContext(), object : SelectOrderDialog.SelectOrderNumberListener {
                override fun onSelectOrderNumber(orderItem: OrderItem) {
                    tvSelectedOrderNumber.text = orderItem.orderNumber
                    compensation.orderNumber = orderItem.orderNumber
                    compensation.orderId = orderItem.id
                }

            }, model)
        }
    }


    private fun initOtherImageSelection() {

        imageHandlerExtraInvoice = ImageHandlerSelection(
                fragment = this@AddCompensationFragment,
                imageView = uploadCompensationInvoiceImage,
                onImageSelectedCallback = {
                    removeCompensationInvoiceImage.isVisible = true
                    saveImage(it?.toBase64() ?: "", ImageType.INVOICE)


                }
        )

        imageHandlerExtraStore = ImageHandlerSelection(
                fragment = this@AddCompensationFragment,
                imageView = uploadCompensationStoreImage,
                onImageSelectedCallback = {
                    removeCompensationStoreImage.isVisible = true
                    saveImage(it?.toBase64() ?: "", ImageType.STORE)


                }
        )
        imageHandlerExtraOrder = ImageHandlerSelection(
                fragment = this@AddCompensationFragment,
                imageView = uploadCompensationOrderImage,
                onImageSelectedCallback = {
                    removeCompensationOrderImage.isVisible = true
                    saveImage(it?.toBase64() ?: "", ImageType.ORDER)


                }
        )
        imageHandlerExtra1 = ImageHandlerSelection(
                fragment = this@AddCompensationFragment,
                imageView = uploadOtherImage1,
                onImageSelectedCallback = {
                    removeOtherImage1.isVisible = true
                    saveImage(it?.toBase64() ?: "", ImageType.OTHER)

                }
        )
        imageHandlerExtra2 = ImageHandlerSelection(
                fragment = this@AddCompensationFragment,
                imageView = uploadOtherImage2,
                onImageSelectedCallback = {
                    removeOtherImage2.isVisible = true
                    saveImage(it?.toBase64() ?: "", ImageType.OTHER)

                }
        )
        imageHandlerExtra3 = ImageHandlerSelection(
                fragment = this@AddCompensationFragment,
                imageView = uploadOtherImage3,
                onImageSelectedCallback = {
                    removeOtherImage3.isVisible = true
                    saveImage(it?.toBase64() ?: "", ImageType.OTHER)

                }
        )


        uploadOtherImage1.setOnClickListener {
            imageType = ImageType.OTHER
            otherImageType = OtherImageType.ONE
            imageHandlerExtra1?.openPickupImageDialog()

        }

        uploadOtherImage2.setOnClickListener {
            imageType = ImageType.OTHER
            otherImageType = OtherImageType.TWO
            imageHandlerExtra2?.openPickupImageDialog()
        }

        uploadOtherImage3.setOnClickListener {
            imageType = ImageType.OTHER
            otherImageType = OtherImageType.THREE
            imageHandlerExtra3?.openPickupImageDialog()
        }

        removeOtherImage1.setOnClickListener {
            removeOtherImage1.visibility = View.GONE
            uploadOtherImage1.setImageResource(R.drawable.ic_insert_image)
            compensation.images.removeAt(compensation.images.size - 1)
        }

        removeOtherImage2.setOnClickListener {
            removeOtherImage2.visibility = View.GONE
            uploadOtherImage2.setImageResource(R.drawable.ic_insert_image)
            compensation.images.removeAt(compensation.images.size - 1)
        }

        removeOtherImage3.setOnClickListener {
            removeOtherImage3.visibility = View.GONE
            uploadOtherImage3.setImageResource(R.drawable.ic_insert_image)
            compensation.images.removeAt(compensation.images.size - 1)
        }
    }

    private fun submitCompensation() {

        if (!checkGeneralValidation())
            return


        if (compensation.type == CompensationType.ORDER_AMOUNT && !checkAmountValidation()) {
            return
        }

        if (compensation.type == CompensationType.DELIVERY_FEE && !checkDeliveryFeeValidation()) {
            return
        }

        if (compensation.type == CompensationType.OTHER && !checkOtherValidation()) {
            return
        }



        compensation.notes = etCompensationNote.text.toString().trim()

        model.createCompensation(compensation)
        model.createLiveData.observe(viewLifecycleOwner, androidx.lifecycle.Observer {
            CompensationSentDialog().showDialog(requireActivity(), it.response.compensationNumber, this)
        })

        model.createCompensationError.observe(viewLifecycleOwner, androidx.lifecycle.Observer {
            doToast(requireContext(), getString(R.string.this_order_has_compensation_already))
        })
    }

    private fun checkOtherValidation(): Boolean {
        if (compensation.images.isEmpty()) {
            YoYo.with(Techniques.Shake).duration(500).playOn(cardUploadOtherImage1)
            doToast(requireContext(), getString(R.string.upload_at_least_one_image))
            return false
        }

        if (etCompensationNote.text.toString().trim().length < 2) {
            YoYo.with(Techniques.Shake).duration(500).playOn(etCompensationNote)
            return false
        }

        return true
    }

    private fun checkDeliveryFeeValidation(): Boolean {
        return true
    }

    private fun checkAmountValidation(): Boolean {
        if (compensation.images.isEmpty()) {
            YoYo.with(Techniques.Shake).duration(500).playOn(linearCompensationInvoiceImage)
            YoYo.with(Techniques.Shake).duration(500).playOn(linearCompensationOrderImage)
            doToast(requireContext(), getString(R.string.invoice_image_and_store_image_is_mandatory))
            return false
        }


        if (removeCompensationInvoiceImage.visibility == View.GONE) {
            YoYo.with(Techniques.Shake).duration(500).playOn(linearCompensationInvoiceImage)
            return false
        }

        if (removeCompensationOrderImage.visibility == View.GONE) {
            YoYo.with(Techniques.Shake).duration(500).playOn(linearCompensationOrderImage)
            return false
        }

        return true
    }

    private fun checkGeneralValidation(): Boolean {
        if (!checkInternet(requireContext()))
            return false

        if (compensation.orderId.isEmpty()) {
            scrollViewAddCompensation.scrollTo(0, tvSelectCompensationOrderNumber.top)
            YoYo.with(Techniques.Shake).duration(500).playOn(LinearSelectCompensationOrderNumber)
            doToast(requireContext(), getString(R.string.please_select_order_id))
            return false
        }

        return true
    }

    private fun getQuestions() {
        model.getQuestions(compensation.type)
        model.questionsLiveData.observe(viewLifecycleOwner, androidx.lifecycle.Observer {
            questions.clear()
            questions.addAll(it)
            questionsAdapter!!.notifyDataSetChanged()
            compensation.questions = questions
        })
    }

    private fun initHeader() {
        ivNewCompensation.setImageResource(R.drawable.icon_feather_info)
        ivNewCompensation.setOnClickListener {
            if (!checkInternet(requireContext()))
                return@setOnClickListener

            CompensationPolicyDialog().showDialog(this,model)
        }

        btnSubmitCompensation.setOnClickListener {
            submitCompensation()
        }

    }


    private fun saveImage(bitmap64: String?, ImageType: Int) {
        val compensationImage = CompensationImage()
        compensationImage.id = ImageType
        compensationImage.base64 = bitmap64 ?: ""
        compensation.images.add(compensationImage)
    }

    private fun initImageSelection() {
        uploadCompensationInvoiceImage.setOnClickListener {
            imageHandlerExtraInvoice?.openPickupImageDialog()
            imageType = ImageType.INVOICE
        }

        uploadCompensationStoreImage.setOnClickListener {
            imageHandlerExtraStore?.openPickupImageDialog()
            imageType = ImageType.STORE
        }

        uploadCompensationOrderImage.setOnClickListener {
            imageHandlerExtraOrder?.openPickupImageDialog()
            imageType = ImageType.ORDER
        }

        removeCompensationInvoiceImage.setOnClickListener {
            removeCompensationInvoiceImage.visibility = View.GONE
            uploadCompensationInvoiceImage.setImageResource(R.drawable.ic_insert_image)
            removeImage(ImageType.INVOICE)
        }

        removeCompensationStoreImage.setOnClickListener {
            removeCompensationStoreImage.visibility = View.GONE
            uploadCompensationStoreImage.setImageResource(R.drawable.ic_insert_image)
            removeImage(ImageType.STORE)

        }

        removeCompensationOrderImage.setOnClickListener {
            removeCompensationOrderImage.visibility = View.GONE
            uploadCompensationOrderImage.setImageResource(R.drawable.ic_insert_image)
            removeImage(ImageType.ORDER)
        }
    }

    private fun removeImage(imageType: Int) {
        compensation.images.forEach {
            if (it.id == imageType) {
                try {
                    compensation.images.remove(it)
                } catch (e: java.lang.Exception) {
                }
            }
        }
    }

    private fun initTabs() {

        tvCompensationTabDeliveryFee.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
        tvCompensationTabDeliveryFee.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.yellow_orange))
        compensation.type = CompensationType.DELIVERY_FEE
        include_select_image_compensation_add.visibility = View.VISIBLE
        tvOtherImageTitle.text = getString(R.string.upload_images)

        if (Locale.getDefault().language == "ar") {
            ivBackCompensation.rotationY = 180f
            tvCompensationTabOrderAmount.setBackgroundResource(R.drawable.curved_white_bg_left)
            tvCompensationTabOther.setBackgroundResource(R.drawable.curved_white_bg_right)
        }

        requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressed = {
            (activity as CompensationActivity).navController!!.popBackStack()
            (activity as CompensationActivity).navController!!.navigate(R.id.compensationListFragment)

        })

        ivBackCompensation.setOnClickListener {
            requireActivity().onBackPressed()
        }

        tvCompensationTabOther.setOnClickListener {
            invalidateTabs()
            compensation.type = CompensationType.OTHER
            include_questions_compensation_add.visibility = View.GONE
            includeUploadOtherImage.visibility = View.VISIBLE
            include_select_image_compensation_add.visibility = View.GONE
            tvCompensationTabOther.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
            if (Locale.getDefault().language == "ar") {
                tvCompensationTabOther.setBackgroundResource(R.drawable.curved_yellow_bg_right)
            } else {
                tvCompensationTabOther.setBackgroundResource(R.drawable.curved_yellow_bg_left)
            }

            removeOtherImage1.visibility = View.GONE
            uploadOtherImage1.setImageResource(R.drawable.ic_insert_image)
            removeOtherImage2.visibility = View.GONE
            uploadOtherImage2.setImageResource(R.drawable.ic_insert_image)
            removeOtherImage3.visibility = View.GONE
            uploadOtherImage3.setImageResource(R.drawable.ic_insert_image)
        }

        tvCompensationTabDeliveryFee.setOnClickListener {
            invalidateTabs()
            compensation.type = CompensationType.DELIVERY_FEE
            model.getQuestions(compensation.type)
            include_questions_compensation_add.visibility = View.VISIBLE
            includeUploadOtherImage.visibility = View.GONE
            include_select_image_compensation_add.visibility = View.VISIBLE
            tvCompensationTabDeliveryFee.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
            tvCompensationTabDeliveryFee.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.yellow_orange))
            resetAttachedImage()
            resetQuestions()

        }

        tvCompensationTabOrderAmount.setOnClickListener {
            invalidateTabs()
            compensation.type = CompensationType.ORDER_AMOUNT
            model.getQuestions(compensation.type)
            include_questions_compensation_add.visibility = View.VISIBLE
            includeUploadOtherImage.visibility = View.GONE
            include_select_image_compensation_add.visibility = View.VISIBLE

            tvCompensationTabOrderAmount.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
            if (Locale.getDefault().language == "ar") {
                tvCompensationTabOrderAmount.setBackgroundResource(R.drawable.curved_yellow_bg_left)
            } else {
                tvCompensationTabOrderAmount.setBackgroundResource(R.drawable.curved_yellow_bg_right)
            }
            resetAttachedImage()
            resetQuestions()
        }
    }

    private fun resetQuestions() {
        questions.forEach {
            it.answer = false
        }

        questionsAdapter!!.notifyDataSetChanged()
        compensation.questions = questions
    }

    private fun resetAttachedImage() {
        removeCompensationOrderImage.visibility = View.GONE
        uploadCompensationOrderImage.setImageResource(R.drawable.ic_insert_image)
        removeCompensationInvoiceImage.visibility = View.GONE
        uploadCompensationInvoiceImage.setImageResource(R.drawable.ic_insert_image)
        removeCompensationStoreImage.visibility = View.GONE
        uploadCompensationStoreImage.setImageResource(R.drawable.ic_insert_image)
    }

    private fun initQuestionsAdapter() {
        questions.clear()
        layoutManager = LinearLayoutManager(activity)
        questionsAdapter = CompensationQuestionAdapter(questions, requireContext(), this)
        rvCompensationQuestionsList.layoutManager = layoutManager
        rvCompensationQuestionsList.setHasFixedSize(true)
        rvCompensationQuestionsList.adapter = questionsAdapter
    }

    private fun invalidateTabs() {
        tvCompensationTabOther.setTextColor(ContextCompat.getColor(requireContext(), R.color.dimgray))
        tvCompensationTabDeliveryFee.setTextColor(ContextCompat.getColor(requireContext(), R.color.dimgray))
        tvCompensationTabOrderAmount.setTextColor(ContextCompat.getColor(requireContext(), R.color.dimgray))


        compensation.images.clear()
        compensation.notes = ""
        etCompensationNote.text.clear()

        tvCompensationTabDeliveryFee.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.white))

        if (Locale.getDefault().language == "ar") {
            tvCompensationTabOrderAmount.setBackgroundResource(R.drawable.curved_white_bg_left)
            tvCompensationTabOther.setBackgroundResource(R.drawable.curved_white_bg_right)
        } else {
            tvCompensationTabOrderAmount.setBackgroundResource(R.drawable.curved_white_bg_right)
            tvCompensationTabOther.setBackgroundResource(R.drawable.curved_white_bg_left)
        }
    }

    override fun onAnswerChange(pos: Int, questionId: Int, answer: Boolean) {
        compensation.questions.forEachIndexed { index, question ->
            if (questionId == question.id)
                compensation.questions[index].answer = answer
        }
    }

    override fun onClickOkNumber() {
        try {
            (activity as CompensationActivity).navController!!.popBackStack()
            (activity as CompensationActivity).navController!!.navigate(R.id.compensationListFragment)
        } catch (e: java.lang.Exception) {
        }
    }


}
