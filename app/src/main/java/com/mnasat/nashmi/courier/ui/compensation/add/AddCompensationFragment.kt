package com.mnasat.nashmi.courier.ui.compensation.add


import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.socket.MessageResponse
import com.mnasat.nashmi.courier.ui.compensation.list.CompensationListAdapter
import com.mnasat.nashmi.courier.ui.compensation.model.*
import com.mnasat.nashmi.courier.ui.compensation.ordersDialog.CompensationOrdersAdapter
import com.mnasat.nashmi.courier.ui.compensation.ordersDialog.SelectOrderDialog
import com.mnasat.nashmi.courier.ui.compensation.policyDialog.CompensationPolicyDialog
import com.mnasat.nashmi.courier.ui.compensation.successDialog.CompensationSentDialog
import com.mnasat.nashmi.courier.ui.dialogs.LogoutDialog
import com.mnasat.nashmi.courier.ui.fragment.BaseFragment
import com.mnasat.nashmi.courier.ui.supportChat.model.SendMessageRequest
import com.mnasat.nashmi.courier.utilis.*
import kotlinx.android.synthetic.main.fragment_add_compensation.*
import kotlinx.android.synthetic.main.fragment_compensation_list.*
import kotlinx.android.synthetic.main.fragment_personal_profile.*
import kotlinx.android.synthetic.main.layout_compensation_questions.*
import kotlinx.android.synthetic.main.layout_compensation_select_image.*
import kotlinx.android.synthetic.main.layout_header_compensation.*
import pl.aprilapps.easyphotopicker.DefaultCallback
import pl.aprilapps.easyphotopicker.EasyImage
import java.io.File
import java.util.*


class AddCompensationFragment : BaseFragment() {

    private var layoutManager: LinearLayoutManager? = null
    private var questionsAdapter: CompensationQuestionAdapter? = null
    private var questions = ArrayList<Question>()
    private var imageType = ImageType.NONE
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

        getQuestions()

        LinearSelectCompensationOrderNumber.setOnClickListener {
            SelectOrderDialog().showDialog(activity!!, object : SelectOrderDialog.SelectOrderNumberListener {
                override fun onSelectOrderNumber() {

                }

            })
        }


    }

    private fun getQuestions() {
        model.getQuestions()
        model.questionsLiveData.observe(this, androidx.lifecycle.Observer {
            questions.addAll(it)
            questionsAdapter!!.notifyDataSetChanged()
        })
    }

    private fun initHeader() {
        ivNewCompensation.setImageResource(R.drawable.icon_feather_info)
        ivNewCompensation.setOnClickListener {
            CompensationPolicyDialog().showDialog(activity!!)
        }

        btnSubmitCompensation.setOnClickListener {
            CompensationSentDialog().showDialog(activity!!)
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
            }
            ImageType.STORE -> {
                uploadCompensationStoreImage.setImageBitmap(bitmap)
                removeCompensationStoreImage.visibility = View.VISIBLE
            }
            ImageType.ORDER -> {
                uploadCompensationOrderImage.setImageBitmap(bitmap)
                removeCompensationOrderImage.visibility = View.VISIBLE
            }
            else -> return
        }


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
            uploadCompensationInvoiceImage.setImageResource(R.drawable.ic_select_image)
        }

        removeCompensationStoreImage.setOnClickListener {
            removeCompensationStoreImage.visibility = View.GONE
            uploadCompensationStoreImage.setImageResource(R.drawable.ic_select_image)
        }

        removeCompensationOrderImage.setOnClickListener {
            removeCompensationOrderImage.visibility = View.GONE
            uploadCompensationOrderImage.setImageResource(R.drawable.ic_select_image)
        }
    }

    private fun initTabs() {

        tvCompensationTabDeliveryFee.setTextColor(ContextCompat.getColor(context!!, R.color.white))
        tvCompensationTabDeliveryFee.setBackgroundColor(ContextCompat.getColor(context!!, R.color.yellow_orange))

        if (Locale.getDefault().language == "ar") {
            ivBackCompensation.rotationY = 180f
            tvCompensationTabOrderAmount.setBackgroundResource(R.drawable.curved_white_bg_left)
            tvCompensationTabOther.setBackgroundResource(R.drawable.curved_white_bg_right)
        }

        ivBackCompensation.setOnClickListener {
            activity!!.onBackPressed()
        }

        tvCompensationTabOther.setOnClickListener {
            invalidateTabs()
            tvCompensationTabOther.setTextColor(ContextCompat.getColor(context!!, R.color.white))
            if (Locale.getDefault().language == "ar") {
                tvCompensationTabOther.setBackgroundResource(R.drawable.curved_yellow_bg_right)
            } else {
                tvCompensationTabOther.setBackgroundResource(R.drawable.curved_yellow_bg_left)
            }
        }

        tvCompensationTabDeliveryFee.setOnClickListener {
            invalidateTabs()
            tvCompensationTabDeliveryFee.setTextColor(ContextCompat.getColor(context!!, R.color.white))
            tvCompensationTabDeliveryFee.setBackgroundColor(ContextCompat.getColor(context!!, R.color.yellow_orange))

        }

        tvCompensationTabOrderAmount.setOnClickListener {
            invalidateTabs()
            tvCompensationTabOrderAmount.setTextColor(ContextCompat.getColor(context!!, R.color.white))
            if (Locale.getDefault().language == "ar") {
                tvCompensationTabOrderAmount.setBackgroundResource(R.drawable.curved_yellow_bg_left)
            } else {
                tvCompensationTabOrderAmount.setBackgroundResource(R.drawable.curved_yellow_bg_right)
            }
        }
    }

    private fun initQuestionsAdapter() {
        questions.clear()
        layoutManager = LinearLayoutManager(activity)
        questionsAdapter = CompensationQuestionAdapter(questions, context!!)
        rvCompensationQuestionsList.layoutManager = layoutManager
        rvCompensationQuestionsList.setHasFixedSize(true)
        rvCompensationQuestionsList.adapter = questionsAdapter
    }

    private fun invalidateTabs() {
        tvCompensationTabOther.setTextColor(ContextCompat.getColor(context!!, R.color.dimgray))
        tvCompensationTabDeliveryFee.setTextColor(ContextCompat.getColor(context!!, R.color.dimgray))
        tvCompensationTabOrderAmount.setTextColor(ContextCompat.getColor(context!!, R.color.dimgray))

        tvCompensationTabDeliveryFee.setBackgroundColor(ContextCompat.getColor(context!!, R.color.white))

        if (Locale.getDefault().language == "ar") {
            tvCompensationTabOrderAmount.setBackgroundResource(R.drawable.curved_white_bg_left)
            tvCompensationTabOther.setBackgroundResource(R.drawable.curved_white_bg_right)
        } else {
            tvCompensationTabOrderAmount.setBackgroundResource(R.drawable.curved_white_bg_right)
            tvCompensationTabOther.setBackgroundResource(R.drawable.curved_white_bg_left)
        }
    }


}
