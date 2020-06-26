package com.mnasat.nashmi.courier.ui.compensation.add


import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.addCallback
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.compensation.activity.CompensationActivity
import com.mnasat.nashmi.courier.ui.compensation.bean.*
import com.mnasat.nashmi.courier.ui.compensation.ordersDialog.SelectOrderDialog
import com.mnasat.nashmi.courier.ui.compensation.policyDialog.CompensationPolicyDialog
import com.mnasat.nashmi.courier.ui.compensation.successDialog.CompensationSentDialog
import com.mnasat.nashmi.courier.ui.activity.base.BaseFragment
import com.mnasat.nashmi.courier.utilis.*
import kotlinx.android.synthetic.main.fragment_add_compensation.*
import kotlinx.android.synthetic.main.layout_compensation_attached_images.*
import kotlinx.android.synthetic.main.layout_compensation_questions.*
import kotlinx.android.synthetic.main.layout_compensation_select_image.*
import kotlinx.android.synthetic.main.layout_header_compensation.*
import pl.aprilapps.easyphotopicker.DefaultCallback
import pl.aprilapps.easyphotopicker.EasyImage
import java.io.File
import java.util.*


class AddCompensationFragment : BaseFragment(), CompensationQuestionAdapter.OnAnswerChangedListener, CompensationSentDialog.ClickOkListener {

    private var layoutManager: LinearLayoutManager? = null
    private var questionsAdapter: CompensationQuestionAdapter? = null
    private var questions = ArrayList<Question>()
    private var imageType = ImageType.OTHER
    private var otherImageType = OtherImageType.ONE
    private var compensation = CompensationItem()
    val model by viewModels<AddCompensationViewModel>()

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
            if (!checkInternet(context!!))
                return@setOnClickListener

            SelectOrderDialog().showDialog(this, activity!!, object : SelectOrderDialog.SelectOrderNumberListener {
                override fun onSelectOrderNumber(orderItem: OrderItem) {
                    tvSelectedOrderNumber.text = orderItem.orderNumber
                    compensation.orderNumber = orderItem.orderNumber
                    compensation.orderId = orderItem.id
                }

            })
        }
    }

    private fun initOtherImageSelection() {
        uploadOtherImage1.setOnClickListener {
            imageType = ImageType.OTHER
            otherImageType = OtherImageType.ONE
            openPickupImageDialog(this, activity!!)
        }

        uploadOtherImage2.setOnClickListener {
            imageType = ImageType.OTHER
            otherImageType = OtherImageType.TWO
            openPickupImageDialog(this, activity!!)
        }

        uploadOtherImage3.setOnClickListener {
            imageType = ImageType.OTHER
            otherImageType = OtherImageType.THREE
            openPickupImageDialog(this, activity!!)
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
        model.createLiveData.observe(this, androidx.lifecycle.Observer {
            CompensationSentDialog().showDialog(activity!!, it.response.compensationNumber, this)
        })

        model.createCompensationError.observe(this, androidx.lifecycle.Observer {
            doToast(context!!, getString(R.string.this_order_has_compensation_already))
        })
    }

    private fun checkOtherValidation(): Boolean {
        if (compensation.images.isEmpty()) {
            YoYo.with(Techniques.Shake).duration(500).playOn(cardUploadOtherImage1)
            doToast(context!!, getString(R.string.upload_at_least_one_image))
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
            doToast(context!!, getString(R.string.invoice_image_and_store_image_is_mandatory))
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
        if (!checkInternet(context!!))
            return false

        if (compensation.orderId.isEmpty()) {
            scrollViewAddCompensation.scrollTo(0, tvSelectCompensationOrderNumber.top)
            YoYo.with(Techniques.Shake).duration(500).playOn(LinearSelectCompensationOrderNumber)
            doToast(context!!, getString(R.string.please_select_order_id))
            return false
        }

        return true
    }

    private fun getQuestions() {
        model.getQuestions(compensation.type)
        model.questionsLiveData.observe(this, androidx.lifecycle.Observer {
            questions.clear()
            questions.addAll(it)
            questionsAdapter!!.notifyDataSetChanged()
            compensation.questions = questions
        })
    }

    private fun initHeader() {
        ivNewCompensation.setImageResource(R.drawable.icon_feather_info)
        ivNewCompensation.setOnClickListener {
            if (!checkInternet(context!!))
                return@setOnClickListener

            CompensationPolicyDialog().showDialog(this, activity!!)
        }

        btnSubmitCompensation.setOnClickListener {
            submitCompensation()
        }

    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, intent: Intent?) {
        if (resultCode != Activity.RESULT_OK) {
            return
        }

        super.onActivityResult(requestCode, resultCode, intent)


        when (requestCode) {
            RC_OPEN_GALLERY -> {
                val bitmap: Bitmap? = getImageFromGallery(this.activity!!, intent)
                if (bitmap == null) {
                    Toast.makeText(context, "invalid image", Toast.LENGTH_SHORT).show()
                    return
                }
                setSelectedImage(bitmap)
            }
            else -> EasyImage.handleActivityResult(requestCode, resultCode, intent, activity, object : DefaultCallback() {
                override fun onImagePickerError(e: Exception?, source: EasyImage.ImageSource?, type: Int) {
                    e!!.printStackTrace()
                }

                override fun onImagesPicked(imageFiles: List<File>, source: EasyImage.ImageSource, easyImageType: Int) {
                    val imagePath = imageFiles[0].absoluteFile.toString()
                    var bitmap = BitmapFactory.decodeFile(imagePath)
                    bitmap = BitmapUtils.rotateBitmap(imagePath, bitmap)
                    setSelectedImage(bitmap)
                }
            })
        }

    }

    private fun setSelectedImage(bitmap: Bitmap) {

        when (imageType) {
            ImageType.INVOICE -> {
                uploadCompensationInvoiceImage.setImageBitmap(bitmap)
                removeCompensationInvoiceImage.visibility = View.VISIBLE
                saveImage(bitmap, ImageType.INVOICE)
            }

            ImageType.STORE -> {
                uploadCompensationStoreImage.setImageBitmap(bitmap)
                removeCompensationStoreImage.visibility = View.VISIBLE
                saveImage(bitmap, ImageType.STORE)
            }

            ImageType.ORDER -> {
                uploadCompensationOrderImage.setImageBitmap(bitmap)
                removeCompensationOrderImage.visibility = View.VISIBLE
                saveImage(bitmap, ImageType.ORDER)
            }

            ImageType.OTHER -> {
                when (otherImageType) {
                    OtherImageType.ONE -> {
                        uploadOtherImage1.setImageBitmap(bitmap)
                        removeOtherImage1.visibility = View.VISIBLE
                        saveImage(bitmap, ImageType.OTHER)
                    }

                    OtherImageType.TWO -> {
                        uploadOtherImage2.setImageBitmap(bitmap)
                        removeOtherImage2.visibility = View.VISIBLE
                        saveImage(bitmap, ImageType.OTHER)
                    }

                    OtherImageType.THREE -> {
                        uploadOtherImage3.setImageBitmap(bitmap)
                        removeOtherImage3.visibility = View.VISIBLE
                        saveImage(bitmap, ImageType.OTHER)
                    }
                }

            }
            else -> return
        }


    }

    private fun saveImage(bitmap: Bitmap, ImageType: Int) {
        val compensationImage = CompensationImage()
        compensationImage.id = ImageType
        compensationImage.base64 = encodeBitmapToBase64(bitmap)!!
        compensation.images.add(compensationImage)
    }

    private fun initImageSelection() {
        uploadCompensationInvoiceImage.setOnClickListener {
            openPickupImageDialog(this, activity!!)
            imageType = ImageType.INVOICE
        }

        uploadCompensationStoreImage.setOnClickListener {
            openPickupImageDialog(this, activity!!)
            imageType = ImageType.STORE
        }

        uploadCompensationOrderImage.setOnClickListener {
            openPickupImageDialog(this, activity!!)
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

        tvCompensationTabDeliveryFee.setTextColor(ContextCompat.getColor(context!!, R.color.white))
        tvCompensationTabDeliveryFee.setBackgroundColor(ContextCompat.getColor(context!!, R.color.yellow_orange))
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
            activity!!.onBackPressed()
        }

        tvCompensationTabOther.setOnClickListener {
            invalidateTabs()
            compensation.type = CompensationType.OTHER
            include_questions_compensation_add.visibility = View.GONE
            includeUploadOtherImage.visibility = View.VISIBLE
            include_select_image_compensation_add.visibility = View.GONE
            tvCompensationTabOther.setTextColor(ContextCompat.getColor(context!!, R.color.white))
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
            tvCompensationTabDeliveryFee.setTextColor(ContextCompat.getColor(context!!, R.color.white))
            tvCompensationTabDeliveryFee.setBackgroundColor(ContextCompat.getColor(context!!, R.color.yellow_orange))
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

            tvCompensationTabOrderAmount.setTextColor(ContextCompat.getColor(context!!, R.color.white))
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
        questionsAdapter = CompensationQuestionAdapter(questions, context!!, this)
        rvCompensationQuestionsList.layoutManager = layoutManager
        rvCompensationQuestionsList.setHasFixedSize(true)
        rvCompensationQuestionsList.adapter = questionsAdapter
    }

    private fun invalidateTabs() {
        tvCompensationTabOther.setTextColor(ContextCompat.getColor(context!!, R.color.dimgray))
        tvCompensationTabDeliveryFee.setTextColor(ContextCompat.getColor(context!!, R.color.dimgray))
        tvCompensationTabOrderAmount.setTextColor(ContextCompat.getColor(context!!, R.color.dimgray))


        compensation.images.clear()
        compensation.notes = ""
        etCompensationNote.text.clear()

        tvCompensationTabDeliveryFee.setBackgroundColor(ContextCompat.getColor(context!!, R.color.white))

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
