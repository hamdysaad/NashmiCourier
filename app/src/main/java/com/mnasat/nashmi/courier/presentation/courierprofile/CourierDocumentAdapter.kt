package com.mnasat.nashmi.courier.presentation.courierprofile

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.CourierDocumentItemBinding
import com.mnasat.nashmi.courier.domain.models.responses.EditDocumentItem
import com.mnasat.nashmi.courier.presentation.utiles.EditDocumentStatuesEnum
import com.mnasat.nashmi.courier.presentation.utiles.setImage
import com.shgardi.imageselector.objects.ShgardiFileUtils

class CourierDocumentAdapter(
    val fragment: Fragment,
    val mContext: Context,
    val listener: OnDocumentListener,
    val canEditDocument: Boolean
) : RecyclerView.Adapter<CourierDocumentAdapter.DocumentViewHolder>() {

    var documents = listOf<EditDocumentItem>()

    fun setDocumentsItems(items: List<EditDocumentItem>) {
        this.documents = items
        notifyDataSetChanged()
    }

    inner class DocumentViewHolder(val binding: CourierDocumentItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DocumentViewHolder {
        return DocumentViewHolder(
            CourierDocumentItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }

    override fun getItemCount(): Int {
        return documents.size
    }

    override fun onBindViewHolder(holder: DocumentViewHolder, position: Int) {
        val item = documents[position]

        setImage(
            item.currentImage,
            holder.binding.ivIdCard,
            mContext,
            R.drawable.empty_document_placeholder
        )
        holder.binding.idCardTitle.text = item.title

        if (!canEditDocument) {
            holder.binding.ivEditIDCard.isVisible = canEditDocument
            return
        }

        handleCurrentState(item, holder)
        holder.binding.ivEditIDCard.setOnClickListener {
            showEditedImage(holder)
            listener.onShowSaveButton(true)
        }

        holder.binding.closeIdEdit.setOnClickListener {
            if (item.editDocumentStatuesType !in listOf(
                    EditDocumentStatuesEnum.Rejected.value, EditDocumentStatuesEnum.Pending.value
                )
            ) {
                holder.binding.IDUpdateGroup.visibility = View.GONE
                holder.binding.ivEditIDCard.visibility = View.VISIBLE
                holder.binding.ivEditedIdCard.setImageResource(R.drawable.gray1_border_bg)
                holder.binding.closeIdEdit.visibility = View.GONE
            } else {
                handleCurrentState(item, holder)
            }
            item.newImageSelected = null
            listener.onShowSaveButton(false, checkOtherItems = true)
        }

        holder.binding.ivEditedIdCard.setOnClickListener {
            listener.onShowSaveButton(true)
            item.imageHandlerSelection.openPickupImageDialog {
                holder.binding.ivEditedIdCard.setImageURI(it?.fileUri)
                item.newImageSelected = ShgardiFileUtils.prepareCourierRegistrationImage(
                    mContext, it?.file ?: return@openPickupImageDialog
                )
                holder.binding.closeIdEdit.isEnabled = true
                holder.binding.closeIdEdit.setImageResource(R.drawable.edit_discard)
                listener.onEnableSaveButton(true)
            }
        }
    }

    private fun handleCurrentState(
        item: EditDocumentItem, holder: DocumentViewHolder
    ) {
        when (item.editDocumentStatuesType) {
            EditDocumentStatuesEnum.Pending.value -> {
                showEditedImage(holder)
                changeCloseEditButton(
                    holder,
                    R.drawable.document_pending,
                    R.string.document_pending,
                    item.updatedImage
                )
            }

            EditDocumentStatuesEnum.Rejected.value -> {
                showEditedImage(holder)
                changeCloseEditButton(
                    holder,
                    R.drawable.reject_document_icon,
                    R.string.document_reject,
                    item.updatedImage,
                    R.color.red_new
                )
            }
            EditDocumentStatuesEnum.Approved.value -> {
                setImage(item.updatedImage, holder.binding.ivIdCard, mContext)
                holder.binding.ivEditedIdCard.setImageResource(0)
                holder.binding.updateText.text = mContext.getString(R.string.update_btn)
                holder.binding.closeIdEdit.setImageResource(R.drawable.edit_discard)
                holder.binding.closeIdEdit.isEnabled = true
                hideEditedImage(holder)
            }
        }
    }

    @SuppressLint("ResourceAsColor")
    private fun changeCloseEditButton(
        holder: DocumentViewHolder,
        newDrawable: Int,
        documentPending: Int,
        updatedImage: String?,
        textColor: Int = R.color.darkgray_2
    ) {
        holder.binding.closeIdEdit.isEnabled = false
        holder.binding.closeIdEdit.setImageResource(newDrawable)
        holder.binding.updateText.text = mContext.getString(documentPending)
        holder.binding.updateText.setTextColor(ContextCompat.getColor(mContext, textColor))
        setImage(updatedImage, holder.binding.ivEditedIdCard, mContext)
    }

    private fun showEditedImage(holder: DocumentViewHolder) {
        holder.binding.IDUpdateGroup.visibility = View.VISIBLE
        holder.binding.ivEditIDCard.visibility = View.GONE
        holder.binding.closeIdEdit.visibility = View.VISIBLE
    }

    private fun hideEditedImage(holder: DocumentViewHolder) {
        holder.binding.IDUpdateGroup.visibility = View.GONE
        holder.binding.ivEditIDCard.visibility = View.VISIBLE
        holder.binding.closeIdEdit.visibility = View.GONE
    }
}