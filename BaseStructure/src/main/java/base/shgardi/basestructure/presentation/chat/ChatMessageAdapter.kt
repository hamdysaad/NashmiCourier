package base.shgardi.basestructure.presentation.chat

import android.annotation.SuppressLint
import android.content.Context
import android.telephony.PhoneNumberUtils
import android.text.method.LinkMovementMethod
import android.text.util.Linkify
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.cardview.widget.CardView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import base.shgardi.basestructure.R
import base.shgardi.basestructure.base.utiles.DateUtils.toTimer
import base.shgardi.basestructure.domain.entities.ChatMessage
import base.shgardi.basestructure.image_url.imageCatalogUrl
import base.shgardi.basestructure.image_url.imageIdentityURL
import base.shgardi.basestructure.image_url.imageOrderingURL
import base.shgardi.basestructure.presentation.utiles.Utils
import base.shgardi.basestructure.presentation.utiles.Utils.copyText
import base.shgardi.basestructure.utils.doToast
import de.hdodenhof.circleimageview.CircleImageView


class ChatMessageAdapter(
    private val listener: ChatClicksListener,
    private val context: Context,
    private val activityLauncher: ActivityResultLauncher<String>
) : RecyclerView.Adapter<ChatMessageAdapter.ViewHolder>() {
    var mMessages = ArrayList<ChatMessage>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(LayoutInflater.from(parent.context).inflate(viewType, parent, false))
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    override fun onBindViewHolder(viewHolder: ViewHolder, position: Int) {
        val message = mMessages[position]

        viewHolder.messageContainer?.background =
            message.chatUserDesign?.backgroundColor?.let { context.resources.getDrawable(it, null) }
        viewHolder.voiceContainer?.background =
            message.chatUserDesign?.backgroundColor?.let { context.resources.getDrawable(it, null) }

        viewHolder.mMessageView?.setTextColor(
            ContextCompat.getColor(
                context, message.chatUserDesign!!.textColor
            )
        )

        when (message.type) {
            ChatMessage.TYPE_TEXT -> {

                viewHolder.mMessageView?.setOnClickListener {
                    if (PhoneNumberUtils.isGlobalPhoneNumber(viewHolder.mMessageView?.text?.toString()))
                        Utils.makeCall(
                            context,
                            viewHolder.mMessageView?.text?.toString() ?: return@setOnClickListener,
                            activityLauncher
                        )
                }

                viewHolder.mMessageView?.setOnLongClickListener {
                    if (PhoneNumberUtils.isGlobalPhoneNumber(viewHolder.mMessageView?.text?.toString()))
                        viewHolder.mMessageView?.text?.toString()
                            ?.let { it1 -> context.copyText(it1) }
                    true
                }

                viewHolder.setTextMessage((message.message as String?)!!)
                viewHolder.mMessageView?.movementMethod = LinkMovementMethod.getInstance()
                viewHolder.mMessageView?.let { Linkify.addLinks(it, Linkify.ALL) }
            }

            ChatMessage.TYPE_IMAGE -> {
                Utils.loadImage(
                    context,
                    imageOrderingURL + message.message as String,
                    null,
                    viewHolder.mImageView
                )
            }
            ChatMessage.TYPE_VOICE -> {
                if (message.voiceTime != 0) viewHolder.tvVoiceTimer?.text =
                    message.voiceTime.toString().toTimer()
                viewHolder.seekBarVoice?.isEnabled = false
            }
        }


        viewHolder.mTimeView!!.text = message.time
        Utils.loadImage(
            context,
            if (message.senderType == 5) imageCatalogUrl + message.senderImageUrl else imageIdentityURL + message.senderImageUrl,
            if (message.senderType == 1) R.drawable.user_logo else if (message.senderType == 2) R.drawable.courier_default else R.drawable.partner_logo,
            viewHolder.ivMessageChatAvatar
        )


        viewHolder.itemView.setOnClickListener {
            listener.onItemClick(position, message)
        }

        viewHolder.ivVoicePlay?.setOnClickListener {
            listener.onAudioItemClick(position, message, viewHolder)
        }

    }

    override fun getItemCount(): Int {
        return mMessages.size
    }

    override fun getItemViewType(position: Int): Int {
        return mMessages[position].matchLayout!!
    }

    fun setData(chatMessages: List<ChatMessage>?) {
        if (chatMessages != null) {
            mMessages.clear()
            mMessages.addAll(chatMessages)
        }
        notifyDataSetChanged()
    }


    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var messageContainer: CardView? = null
        var mMessageView: TextView? = null
        var mMessageBg: ImageView? = null
        var mImageView: ImageView? = null
        var ivVoicePlay: ImageView? = null
        var seekBarVoice: SeekBar? = null
        var tvVoiceTimer: TextView? = null
        var mTimeView: TextView? = null
        var mSenderName: TextView? = null
        var ivMessageChatAvatar: CircleImageView? = null
        var voiceContainer: ConstraintLayout? = null
        var progress: ProgressBar? = null

        init {
            mTimeView = itemView.findViewById(R.id.tv_time_item_chat) as TextView
            mSenderName = itemView.findViewById(R.id.tv_sender_name) as TextView
            ivMessageChatAvatar = itemView.findViewById(R.id.ivMessageChatPP) as CircleImageView
            mMessageView = itemView.findViewById(R.id.tv_chat_message) as TextView?
            mImageView = itemView.findViewById(R.id.iv_chat_image) as ImageView?
            ivVoicePlay = itemView.findViewById(R.id.iv_chat_voice) as ImageView?
            tvVoiceTimer = itemView.findViewById(R.id.tv_timer_chat_voice) as TextView?
            voiceContainer = itemView.findViewById(R.id.message_container) as ConstraintLayout?
            seekBarVoice = itemView.findViewById(R.id.seekBar_chat_voice) as SeekBar?
            progress = itemView.findViewById(R.id.iv_chat_voice_progress) as ProgressBar?
            messageContainer = itemView.findViewById(R.id.card_message_container)
        }

        fun setTextMessage(message: String) {
            mMessageView?.text = message
        }

    }

}