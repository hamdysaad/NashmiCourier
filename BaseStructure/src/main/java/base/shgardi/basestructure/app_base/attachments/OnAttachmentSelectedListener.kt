package base.shgardi.basestructure.app_base.attachments

import base.shgardi.basestructure.app_base.attachments.models.AttachmentModel

interface OnAttachmentSelectedListener {

    fun onAttachmentsSelected(attachments: List<AttachmentModel?>)
}