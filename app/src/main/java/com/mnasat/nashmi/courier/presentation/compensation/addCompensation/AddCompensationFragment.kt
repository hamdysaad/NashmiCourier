package com.mnasat.nashmi.courier.presentation.compensation.addCompensation


import android.os.Bundle
import android.view.View
import androidx.activity.addCallback
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentAddCompensationBinding
import com.mnasat.nashmi.courier.presentation.compensation.CompensationActivity
import com.mnasat.nashmi.courier.presentation.compensation.CompensationPolicyDialog
import com.mnasat.nashmi.courier.presentation.compensation.CompensationSentDialog
import com.mnasat.nashmi.courier.presentation.models.*
import com.mnasat.nashmi.courier.presentation.selectorder.SelectOrderDialog
import com.mnasat.nashmi.courier.presentation.utiles.checkInternet
import com.mnasat.nashmi.courier.presentation.utiles.doToast
import com.shgardi.basecore.presentation.bases.BaseFragment
import com.shgardi.imageselector.ImageHandlerSelection
import dagger.hilt.android.AndroidEntryPoint
import java.util.*

@AndroidEntryPoint
class AddCompensationFragment : BaseFragment<FragmentAddCompensationBinding>(),
    CompensationQuestionAdapter.OnAnswerChangedListener, CompensationSentDialog.ClickOkListener {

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


    override fun initUI(savedInstanceState: Bundle?) {
        initHeader()

        initTabs()

        initQuestionsAdapter()

        initImageSelection()

        initOtherImageSelection()

        getQuestions()

        initOrderNumberDialog()
    }


    private fun initOrderNumberDialog() {
        binding.LinearSelectCompensationOrderNumber.setOnClickListener {
            if (!checkInternet(requireContext())) return@setOnClickListener

            SelectOrderDialog().showDialog(
                requireContext(), object : SelectOrderDialog.SelectOrderNumberListener {
                    override fun onSelectOrderNumber(orderItem: OrderItem) {
                        binding.tvSelectedOrderNumber.text = orderItem.orderNumber
                        compensation.orderNumber = orderItem.orderNumber
                        compensation.orderId = orderItem.id
                    }

                }, model
            )
        }
    }


    private fun initOtherImageSelection() {

        imageHandlerExtraInvoice = ImageHandlerSelection(fragment = this@AddCompensationFragment,
            imageView = binding.includeSelectImageCompensationAdd.uploadCompensationInvoiceImage,
            onImageSelectedCallback = {
                binding.includeSelectImageCompensationAdd.removeCompensationInvoiceImage.isVisible =
                    true
                saveImage(it?.toBase64() ?: "", ImageType.INVOICE)


            })

        imageHandlerExtraStore = ImageHandlerSelection(fragment = this@AddCompensationFragment,
            imageView = binding.includeSelectImageCompensationAdd.uploadCompensationStoreImage,
            onImageSelectedCallback = {
                binding.includeSelectImageCompensationAdd.removeCompensationStoreImage.isVisible =
                    true
                saveImage(it?.toBase64() ?: "", ImageType.STORE)


            })
        imageHandlerExtraOrder = ImageHandlerSelection(fragment = this@AddCompensationFragment,
            imageView = binding.includeSelectImageCompensationAdd.uploadCompensationOrderImage,
            onImageSelectedCallback = {
                binding.includeSelectImageCompensationAdd.removeCompensationOrderImage.isVisible =
                    true
                saveImage(it?.toBase64() ?: "", ImageType.ORDER)


            })
        imageHandlerExtra1 = ImageHandlerSelection(fragment = this@AddCompensationFragment,
            imageView = binding.includeUploadOtherImage.uploadOtherImage1,
            onImageSelectedCallback = {
                binding.includeUploadOtherImage.removeOtherImage1.isVisible = true
                saveImage(it?.toBase64() ?: "", ImageType.OTHER)

            })
        imageHandlerExtra2 = ImageHandlerSelection(fragment = this@AddCompensationFragment,
            imageView = binding.includeUploadOtherImage.uploadOtherImage2,
            onImageSelectedCallback = {
                binding.includeUploadOtherImage.removeOtherImage2.isVisible = true
                saveImage(it?.toBase64() ?: "", ImageType.OTHER)

            })
        imageHandlerExtra3 = ImageHandlerSelection(fragment = this@AddCompensationFragment,
            imageView = binding.includeUploadOtherImage.uploadOtherImage3,
            onImageSelectedCallback = {
                binding.includeUploadOtherImage.removeOtherImage3.isVisible = true
                saveImage(it?.toBase64() ?: "", ImageType.OTHER)

            })


        binding.includeUploadOtherImage.uploadOtherImage1.setOnClickListener {
            imageType = ImageType.OTHER
            otherImageType = OtherImageType.ONE
            imageHandlerExtra1?.openPickupImageDialog()

        }

        binding.includeUploadOtherImage.uploadOtherImage2.setOnClickListener {
            imageType = ImageType.OTHER
            otherImageType = OtherImageType.TWO
            imageHandlerExtra2?.openPickupImageDialog()
        }

        binding.includeUploadOtherImage.uploadOtherImage3.setOnClickListener {
            imageType = ImageType.OTHER
            otherImageType = OtherImageType.THREE
            imageHandlerExtra3?.openPickupImageDialog()
        }

        binding.includeUploadOtherImage.removeOtherImage1.setOnClickListener {
            binding.includeUploadOtherImage.removeOtherImage1.visibility = View.GONE
            binding.includeUploadOtherImage.uploadOtherImage1.setImageResource(R.drawable.ic_insert_image)
            compensation.images.removeAt(compensation.images.size - 1)
        }

        binding.includeUploadOtherImage.removeOtherImage2.setOnClickListener {
            binding.includeUploadOtherImage.removeOtherImage2.visibility = View.GONE
            binding.includeUploadOtherImage.uploadOtherImage2.setImageResource(R.drawable.ic_insert_image)
            compensation.images.removeAt(compensation.images.size - 1)
        }

        binding.includeUploadOtherImage.removeOtherImage3.setOnClickListener {
            binding.includeUploadOtherImage.removeOtherImage3.visibility = View.GONE
            binding.includeUploadOtherImage.uploadOtherImage3.setImageResource(R.drawable.ic_insert_image)
            compensation.images.removeAt(compensation.images.size - 1)
        }
    }

    private fun submitCompensation() {

        if (!checkGeneralValidation()) return


        if (compensation.type == CompensationType.ORDER_AMOUNT && !checkAmountValidation()) {
            return
        }

        if (compensation.type == CompensationType.DELIVERY_FEE && !checkDeliveryFeeValidation()) {
            return
        }

        if (compensation.type == CompensationType.OTHER && !checkOtherValidation()) {
            return
        }



        compensation.notes = binding.etCompensationNote.text.toString().trim()

        model.createCompensation(compensation)
        model.createLiveData.observe(viewLifecycleOwner) {
            CompensationSentDialog().showDialog(
                requireActivity(), it.response.compensationNumber, this
            )
        }

        model.createCompensationError.observe(viewLifecycleOwner) {
            doToast(requireContext(), getString(R.string.this_order_has_compensation_already))
        }
    }

    private fun checkOtherValidation(): Boolean {
        if (compensation.images.isEmpty()) {
            YoYo.with(Techniques.Shake).duration(500)
                .playOn(binding.includeUploadOtherImage.cardUploadOtherImage1)
            doToast(requireContext(), getString(R.string.upload_at_least_one_image))
            return false
        }

        if (binding.etCompensationNote.text.toString().trim().length < 2) {
            YoYo.with(Techniques.Shake).duration(500).playOn(binding.etCompensationNote)
            return false
        }

        return true
    }

    private fun checkDeliveryFeeValidation(): Boolean {
        return true
    }

    private fun checkAmountValidation(): Boolean {
        if (compensation.images.isEmpty()) {
            YoYo.with(Techniques.Shake).duration(500)
                .playOn(binding.includeSelectImageCompensationAdd.linearCompensationInvoiceImage)
            YoYo.with(Techniques.Shake).duration(500)
                .playOn(binding.includeSelectImageCompensationAdd.linearCompensationOrderImage)
            doToast(
                requireContext(), getString(R.string.invoice_image_and_store_image_is_mandatory)
            )
            return false
        }


        if (binding.includeSelectImageCompensationAdd.removeCompensationInvoiceImage.visibility == View.GONE) {
            YoYo.with(Techniques.Shake).duration(500)
                .playOn(binding.includeSelectImageCompensationAdd.linearCompensationInvoiceImage)
            return false
        }

        if (binding.includeSelectImageCompensationAdd.removeCompensationOrderImage.visibility == View.GONE) {
            YoYo.with(Techniques.Shake).duration(500)
                .playOn(binding.includeSelectImageCompensationAdd.linearCompensationOrderImage)
            return false
        }

        return true
    }

    private fun checkGeneralValidation(): Boolean {
        if (!checkInternet(requireContext())) return false

        if (compensation.orderId.isEmpty()) {
            binding.scrollViewAddCompensation.scrollTo(
                0, binding.tvSelectCompensationOrderNumber.top
            )
            YoYo.with(Techniques.Shake).duration(500)
                .playOn(binding.LinearSelectCompensationOrderNumber)
            doToast(requireContext(), getString(R.string.please_select_order_id))
            return false
        }

        return true
    }

    private fun getQuestions() {
        model.getQuestions(compensation.type)
        model.questionsLiveData.observe(viewLifecycleOwner) {
            questions.clear()
            questions.addAll(it!!)
            questionsAdapter!!.notifyDataSetChanged()
            compensation.questions = questions
        }
    }

    private fun initHeader() {
        binding.headerView.ivNewCompensation.setImageResource(R.drawable.icon_feather_info)
        binding.headerView.ivNewCompensation.setOnClickListener {
            if (!checkInternet(requireContext())) return@setOnClickListener

            CompensationPolicyDialog().showDialog(this, model)
        }

        binding.btnSubmitCompensation.setOnClickListener {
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
        binding.includeSelectImageCompensationAdd.uploadCompensationInvoiceImage.setOnClickListener {
            imageHandlerExtraInvoice?.openPickupImageDialog()
            imageType = ImageType.INVOICE
        }

        binding.includeSelectImageCompensationAdd.uploadCompensationStoreImage.setOnClickListener {
            imageHandlerExtraStore?.openPickupImageDialog()
            imageType = ImageType.STORE
        }

        binding.includeSelectImageCompensationAdd.uploadCompensationOrderImage.setOnClickListener {
            imageHandlerExtraOrder?.openPickupImageDialog()
            imageType = ImageType.ORDER
        }

        binding.includeSelectImageCompensationAdd.removeCompensationInvoiceImage.setOnClickListener {
            binding.includeSelectImageCompensationAdd.removeCompensationInvoiceImage.visibility =
                View.GONE
            binding.includeSelectImageCompensationAdd.uploadCompensationInvoiceImage.setImageResource(
                R.drawable.ic_insert_image
            )
            removeImage(ImageType.INVOICE)
        }

        binding.includeSelectImageCompensationAdd.removeCompensationStoreImage.setOnClickListener {
            binding.includeSelectImageCompensationAdd.removeCompensationStoreImage.visibility =
                View.GONE
            binding.includeSelectImageCompensationAdd.uploadCompensationStoreImage.setImageResource(
                R.drawable.ic_insert_image
            )
            removeImage(ImageType.STORE)

        }

        binding.includeSelectImageCompensationAdd.removeCompensationOrderImage.setOnClickListener {
            binding.includeSelectImageCompensationAdd.removeCompensationOrderImage.visibility =
                View.GONE
            binding.includeSelectImageCompensationAdd.uploadCompensationOrderImage.setImageResource(
                R.drawable.ic_insert_image
            )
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

        binding.tvCompensationTabDeliveryFee.setTextColor(
            ContextCompat.getColor(
                requireContext(), R.color.white
            )
        )
        binding.tvCompensationTabDeliveryFee.setBackgroundColor(
            ContextCompat.getColor(
                requireContext(), R.color.yellow_orange
            )
        )
        compensation.type = CompensationType.DELIVERY_FEE
        binding.includeSelectImageCompensationAdd.root.visibility = View.VISIBLE
        binding.includeUploadOtherImage.tvOtherImageTitle.text = getString(R.string.upload_images)

        if (Locale.getDefault().language == "ar") {
            binding.headerView.ivBackCompensation.rotationY = 180f
            binding.tvCompensationTabOrderAmount.setBackgroundResource(R.drawable.curved_white_bg_left)
            binding.tvCompensationTabOther.setBackgroundResource(R.drawable.curved_white_bg_right)
        }

        requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressed = {
            (activity as CompensationActivity).navController!!.popBackStack()
            (activity as CompensationActivity).navController!!.navigate(R.id.compensationListFragment)

        })

        binding.headerView.ivBackCompensation.setOnClickListener {
            requireActivity().onBackPressed()
        }

        binding.tvCompensationTabOther.setOnClickListener {
            invalidateTabs()
            compensation.type = CompensationType.OTHER
            binding.includeQuestionsCompensationAdd.root.visibility = View.GONE
            binding.includeUploadOtherImage.root.visibility = View.VISIBLE
            binding.includeSelectImageCompensationAdd.root.visibility = View.GONE
            binding.tvCompensationTabOther.setTextColor(
                ContextCompat.getColor(
                    requireContext(), R.color.white
                )
            )
            if (Locale.getDefault().language == "ar") {
                binding.tvCompensationTabOther.setBackgroundResource(R.drawable.curved_yellow_bg_right)
            } else {
                binding.tvCompensationTabOther.setBackgroundResource(R.drawable.curved_yellow_bg_left)
            }

            binding.includeUploadOtherImage.removeOtherImage1.visibility = View.GONE
            binding.includeUploadOtherImage.uploadOtherImage1.setImageResource(R.drawable.ic_insert_image)
            binding.includeUploadOtherImage.removeOtherImage2.visibility = View.GONE
            binding.includeUploadOtherImage.uploadOtherImage2.setImageResource(R.drawable.ic_insert_image)
            binding.includeUploadOtherImage.removeOtherImage3.visibility = View.GONE
            binding.includeUploadOtherImage.uploadOtherImage3.setImageResource(R.drawable.ic_insert_image)
        }

        binding.tvCompensationTabDeliveryFee.setOnClickListener {
            invalidateTabs()
            compensation.type = CompensationType.DELIVERY_FEE
            model.getQuestions(compensation.type)
            binding.includeQuestionsCompensationAdd.root.visibility = View.VISIBLE
            binding.includeUploadOtherImage.root.visibility = View.GONE
            binding.includeSelectImageCompensationAdd.root.visibility = View.VISIBLE
            binding.tvCompensationTabDeliveryFee.setTextColor(
                ContextCompat.getColor(
                    requireContext(), R.color.white
                )
            )
            binding.tvCompensationTabDeliveryFee.setBackgroundColor(
                ContextCompat.getColor(
                    requireContext(), R.color.yellow_orange
                )
            )
            resetAttachedImage()
            resetQuestions()

        }

        binding.tvCompensationTabOrderAmount.setOnClickListener {
            invalidateTabs()
            compensation.type = CompensationType.ORDER_AMOUNT
            model.getQuestions(compensation.type)
            binding.includeQuestionsCompensationAdd.root.visibility = View.VISIBLE
            binding.includeUploadOtherImage.root.visibility = View.GONE
            binding.includeQuestionsCompensationAdd.root.visibility = View.VISIBLE

            binding.tvCompensationTabOrderAmount.setTextColor(
                ContextCompat.getColor(
                    requireContext(), R.color.white
                )
            )
            if (Locale.getDefault().language == "ar") {
                binding.tvCompensationTabOrderAmount.setBackgroundResource(R.drawable.curved_yellow_bg_left)
            } else {
                binding.tvCompensationTabOrderAmount.setBackgroundResource(R.drawable.curved_yellow_bg_right)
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
        binding.includeSelectImageCompensationAdd.removeCompensationOrderImage.visibility =
            View.GONE
        binding.includeSelectImageCompensationAdd.uploadCompensationOrderImage.setImageResource(R.drawable.ic_insert_image)
        binding.includeSelectImageCompensationAdd.removeCompensationInvoiceImage.visibility =
            View.GONE
        binding.includeSelectImageCompensationAdd.uploadCompensationInvoiceImage.setImageResource(R.drawable.ic_insert_image)
        binding.includeSelectImageCompensationAdd.removeCompensationStoreImage.visibility =
            View.GONE
        binding.includeSelectImageCompensationAdd.uploadCompensationStoreImage.setImageResource(R.drawable.ic_insert_image)
    }

    private fun initQuestionsAdapter() {
        questions.clear()
        layoutManager = LinearLayoutManager(activity)
        questionsAdapter = CompensationQuestionAdapter(questions, this)
        binding.includeQuestionsCompensationAdd.rvCompensationQuestionsList.layoutManager =
            layoutManager
        binding.includeQuestionsCompensationAdd.rvCompensationQuestionsList.setHasFixedSize(true)
        binding.includeQuestionsCompensationAdd.rvCompensationQuestionsList.adapter =
            questionsAdapter
    }

    private fun invalidateTabs() {
        binding.tvCompensationTabOther.setTextColor(
            ContextCompat.getColor(
                requireContext(), R.color.dimgray
            )
        )
        binding.tvCompensationTabDeliveryFee.setTextColor(
            ContextCompat.getColor(
                requireContext(), R.color.dimgray
            )
        )
        binding.tvCompensationTabOrderAmount.setTextColor(
            ContextCompat.getColor(
                requireContext(), R.color.dimgray
            )
        )


        compensation.images.clear()
        compensation.notes = ""
        binding.etCompensationNote.text.clear()

        binding.tvCompensationTabDeliveryFee.setBackgroundColor(
            ContextCompat.getColor(
                requireContext(), R.color.white
            )
        )

        if (Locale.getDefault().language == "ar") {
            binding.tvCompensationTabOrderAmount.setBackgroundResource(R.drawable.curved_white_bg_left)
            binding.tvCompensationTabOther.setBackgroundResource(R.drawable.curved_white_bg_right)
        } else {
            binding.tvCompensationTabOrderAmount.setBackgroundResource(R.drawable.curved_white_bg_right)
            binding.tvCompensationTabOther.setBackgroundResource(R.drawable.curved_white_bg_left)
        }
    }

    override fun onAnswerChange(pos: Int, questionId: Int, answer: Boolean) {
        compensation.questions.forEachIndexed { index, question ->
            if (questionId == question.id) compensation.questions[index].answer = answer
        }
    }

    override fun onClickOkNumber() {
        try {
            (activity as CompensationActivity).navController!!.popBackStack()
            (activity as CompensationActivity).navController!!.navigate(R.id.compensationListFragment)
        } catch (e: java.lang.Exception) {
        }
    }

    override val layoutRes: Int
        get() = R.layout.fragment_add_compensation


}
