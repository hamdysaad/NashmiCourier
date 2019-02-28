package com.mnasat.nashmi.courier.ui.fragment.chat


import android.os.Bundle
import android.support.v4.app.Fragment
import android.support.v7.app.AppCompatActivity
import android.support.v7.widget.LinearLayoutManager
import android.support.v7.widget.RecyclerView
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.Message
import com.mnasat.nashmi.courier.model.chat.Body
import com.mnasat.nashmi.courier.model.chat.ChatModel
import com.mnasat.nashmi.courier.service.Request
import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication
import com.mnasat.nashmi.courier.utilis.hideKeyboardFromFragment
import com.mnasat.nashmi.courier.utilis.makeCall
import com.smartarmenia.dotnetcoresignalrclientjava.HubEventListener
import kotlinx.android.synthetic.main.fragment_chat.view.*

import org.json.JSONObject
import java.util.*


class ChatFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private var mAdapter: RecyclerView.Adapter<*>? = null
    private val mMessages = ArrayList<Message>()
    private var mTyping = false
    lateinit var rootView: View
    private var sendMyMessage: String = ""


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        rootView = inflater.inflate(R.layout.fragment_chat, container, false)

        recyclerView = rootView.findViewById(R.id.recyclerChat) as RecyclerView
        recyclerView.layoutManager = LinearLayoutManager(activity)
        mAdapter = MessageAdapter(this!!.context!!, mMessages)
        recyclerView.adapter = mAdapter
        (activity as AppCompatActivity).supportActionBar!!.elevation = 0F


        rootView.et_write_message_chat_screen.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(text: Editable?) {
            }

            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                if (!mTyping) {

                }
            }

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
            }
        })

        NashmiApplication.socketService!!.subscribe("ReceiveMessage", receiveMessageListner)

        rootView.btn_call_driver_chat_screen.setOnClickListener {
            makeCall(this!!.activity!!, "01117178454")
        }

        rootView.btn_send_message.setOnClickListener {
            mTyping = true

            val chatModel = ChatModel()
            chatModel.type = "chat"
            chatModel.subtype = "message"
            val body = Body()
            body.message = rootView.et_write_message_chat_screen.text.toString()
            body.orderId = "123456"
            chatModel.body = body
            sendMyMessage = rootView.et_write_message_chat_screen.text.toString()
//            addMessage(rootView.et_write_message_chat_screen.text.toString(), Message.TYPE_MESSAGE_SENT)
            NashmiApplication.socketService!!.sendMessage("SendMessage", chatModel)
            rootView.et_write_message_chat_screen.setText("")
        }

        return rootView

    }

    val receiveMessageListner = HubEventListener {
        val jsonData = it!!.arguments[0]
        val jsonObject: JSONObject = JSONObject(jsonData.asString)
        val body:JSONObject = jsonObject.get("Body") as JSONObject
        val receivedMessage = body.get("message").toString()
        addMessage(sendMyMessage, Message.TYPE_MESSAGE_SENT)
        addMessage(receivedMessage, Message.TYPE_MESSAGE_RECEIVED)
    }

    private fun addMessage(msg: String, msgType: Int) {
        if (msg == "")
            return

        mMessages.add(Message.Builder(msgType).message(msg).build())
        (mAdapter as MessageAdapter).notifyItemInserted(mMessages.size - 1)

     //   recyclerView.postDelayed({
            recyclerView.smoothScrollToPosition(recyclerView.adapter!!.getItemCount() - 1)
       // }, 100)

    }


    override fun onDestroyView() {
        super.onDestroyView()
        if (activity != null)
            hideKeyboardFromFragment(activity!!, rootView)
    }


}
