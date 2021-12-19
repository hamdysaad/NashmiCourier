package com.mnasat.nashmi.courier.presentation.courierprofile

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import base.shgardi.basestructure.utils.ImageHandlerSelection
import base.shgardi.basestructure.utils.compressBitmap
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.models.responses.EditDocumentItem
import com.mnasat.nashmi.courier.presentation.utiles.setImage
import kotlinx.android.synthetic.main.courier_document_item.view.*

class CourierDocumentAdapter(
    val fragment: NewCardsFragment, val mContext: Context, val listener: OnDocumentListener
) : RecyclerView.Adapter<CourierDocumentAdapter.AreasViewHolder>() {

    var documents = listOf<EditDocumentItem>()

    fun setDocumentsItems(items: List<EditDocumentItem>) {
        this.documents = items
        notifyDataSetChanged()
    }

    inner class AreasViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AreasViewHolder {
        return AreasViewHolder(
            LayoutInflater.from(parent.context)
                .inflate(R.layout.courier_document_item, parent, false)
        )
    }

    override fun getItemCount(): Int {
        return documents.size
    }

    override fun onBindViewHolder(holder: AreasViewHolder, position: Int) {
        val item = documents[position]

        setImage(item.currentImage, holder.itemView.ivIdCard, mContext)
        holder.itemView.idCardTitle.text = item.title

        holder.itemView.ivEditIDCard.setOnClickListener {
            holder.itemView.ID_update_group.visibility = View.VISIBLE
            holder.itemView.ivEditIDCard.visibility = View.GONE
            holder.itemView.close_id_edit.visibility = View.VISIBLE
            listener.onShowSaveButton(true)
        }

        holder.itemView.close_id_edit.setOnClickListener {
            holder.itemView.ID_update_group.visibility = View.GONE
            holder.itemView.ivEditIDCard.visibility = View.VISIBLE
            holder.itemView.close_id_edit.visibility = View.GONE
        }

        holder.itemView.ivEditedIdCard.setOnClickListener {
            item.imageHandlerSelection.openPickupImageDialog {
                holder.itemView.ivEditedIdCard.setImageURI(it?.fileUri)
                item.newImageSelected = compressBitmap(
                    mContext,
                    item.imageHandlerSelection.getSelectedAttachmentModel()?.toBitmap()
                        ?: return@openPickupImageDialog
                )
                listener.onEnableSaveButton(true)
            }
        }
    }
}