package base.shgardi.basestructure.app_base.attachments.image_from_gallary

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import base.shgardi.basestructure.app_base.attachments.OnAttachmentSelectedListener
import base.shgardi.basestructure.app_base.attachments.BaseAttachment


open class ImageFromGallary : BaseAttachment {


    constructor(
        fragment: Fragment?,
        isMulti: Boolean = false,
        onAttachmentSelectedListener: OnAttachmentSelectedListener? = null) : super(fragment, isMulti, onAttachmentSelectedListener)


    constructor(
        activity: AppCompatActivity,
        isMulti: Boolean = false,
        onAttachmentSelectedListener: OnAttachmentSelectedListener? = null) : super(activity, isMulti, onAttachmentSelectedListener)


    override fun createIntent(): Intent? {
        val intent = Intent()
        intent.action = Intent.ACTION_GET_CONTENT
        intent.addCategory(Intent.CATEGORY_OPENABLE)
        intent.type = "image/*"

        return intent

    }
}