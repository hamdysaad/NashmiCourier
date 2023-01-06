package base.shgardi.basestructure.app_base.attachments

import android.content.Intent
import androidx.fragment.app.Fragment


class FileAttachment(fragment: Fragment?= null,
                     isMulti : Boolean = false,
                     onAttachmentSelectedListener : OnAttachmentSelectedListener? = null
) : BaseAttachment(fragment , isMulti , onAttachmentSelectedListener) {



    override fun createIntent(): Intent? {
        val intent = Intent()
        intent.type = "*/*"
        intent.action = Intent.ACTION_GET_CONTENT
        intent.addCategory(Intent.CATEGORY_OPENABLE)

        return intent

    }
}