package com.mnasat.nashmi.courier.presentation.courierprofile

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import base.shgardi.basestructure.utils.compressBitmap
import base.shgardi.basestructure.utils.compressFile
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.models.responses.EditDocumentItem
import com.mnasat.nashmi.courier.presentation.utiles.EditDocumentStatuesEnum
import com.mnasat.nashmi.courier.presentation.utiles.setImage
import kotlinx.android.synthetic.main.courier_document_item.view.*

class CourierDocumentAdapter(
    val fragment: EditProfileDocumentsFragment,
    val mContext: Context,
    val listener: OnDocumentListener,
    val canEditDocument: Boolean
) : RecyclerView.Adapter<CourierDocumentAdapter.DocumentViewHolder>() {

    var documents = listOf<EditDocumentItem>()

    fun setDocumentsItems(items: List<EditDocumentItem>) {
        this.documents = items
        notifyDataSetChanged()
    }

    inner class DocumentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DocumentViewHolder {
        return DocumentViewHolder(
            LayoutInflater.from(parent.context)
                .inflate(R.layout.courier_document_item, parent, false)
        )
    }

    override fun getItemCount(): Int {
        return documents.size
    }

    override fun onBindViewHolder(holder: DocumentViewHolder, position: Int) {
        val item = documents[position]

        setImage(item.currentImage, holder.itemView.ivIdCard, mContext,R.drawable.empty_document_placeholder)
        holder.itemView.idCardTitle.text = item.title

        if (!canEditDocument) {
            holder.itemView.ivEditIDCard.isVisible = canEditDocument
                return
        }

        handleCurrentState(item, holder)
        holder.itemView.ivEditIDCard.setOnClickListener {
            showEditedImage(holder)
            listener.onShowSaveButton(true)
        }

        holder.itemView.close_id_edit.setOnClickListener {
            if (item.editDocumentStatuesType !in listOf(
                    EditDocumentStatuesEnum.Rejected.value,
                    EditDocumentStatuesEnum.Pending.value
                )
            ) {
                holder.itemView.ID_update_group.visibility = View.GONE
                holder.itemView.ivEditIDCard.visibility = View.VISIBLE
                holder.itemView.ivEditedIdCard.setImageResource(R.drawable.gray1_border_bg)
                holder.itemView.close_id_edit.visibility = View.GONE
            } else {
                handleCurrentState(item, holder)
            }
            item.newImageSelected = null
            listener.onShowSaveButton(false, checkOtherItems = true)
        }

        holder.itemView.ivEditedIdCard.setOnClickListener {
            listener.onShowSaveButton(true)
            item.imageHandlerSelection.openPickupImageDialog {
                holder.itemView.ivEditedIdCard.setImageURI(it?.fileUri)
                item.newImageSelected = compressFile(
                    mContext,
                    it?.file ?: return@openPickupImageDialog
                )
                holder.itemView.close_id_edit.isEnabled = true
                holder.itemView.close_id_edit.setImageResource(R.drawable.edit_discard)
                listener.onEnableSaveButton(true)
            }
        }
    }

    private fun handleCurrentState(
        item: EditDocumentItem,
        holder: DocumentViewHolder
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
                setImage(item.updatedImage, holder.itemView.ivIdCard, mContext)
                holder.itemView.ivEditedIdCard.setImageResource(0)
                holder.itemView.update_text.text = mContext.getString(R.string.update_btn)
                holder.itemView.close_id_edit.setImageResource(R.drawable.edit_discard)
                holder.itemView.close_id_edit.isEnabled = true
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
        holder.itemView.close_id_edit.isEnabled = false
        holder.itemView.close_id_edit.setImageResource(newDrawable)
        holder.itemView.update_text.text = mContext.getString(documentPending)
        holder.itemView.update_text.setTextColor(mContext.getColor(textColor))
        setImage(updatedImage, holder.itemView.ivEditedIdCard, mContext)
    }

    private fun showEditedImage(holder: DocumentViewHolder) {
        holder.itemView.ID_update_group.visibility = View.VISIBLE
        holder.itemView.ivEditIDCard.visibility = View.GONE
        holder.itemView.close_id_edit.visibility = View.VISIBLE
    }

    private fun hideEditedImage(holder: DocumentViewHolder) {
        holder.itemView.ID_update_group.visibility = View.GONE
        holder.itemView.ivEditIDCard.visibility = View.VISIBLE
        holder.itemView.close_id_edit.visibility = View.GONE
    }
}