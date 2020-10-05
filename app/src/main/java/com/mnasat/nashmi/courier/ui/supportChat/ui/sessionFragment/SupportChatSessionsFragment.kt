package com.mnasat.nashmi.courier.ui.supportChat.ui.sessionFragment


import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.addCallback
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import androidx.navigation.Navigation
import androidx.recyclerview.widget.LinearLayoutManager
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.ChatMessageType
import com.mnasat.nashmi.courier.ui.activity.base.BaseFragment
import com.mnasat.nashmi.courier.ui.supportChat.model.SessionStatus
import com.mnasat.nashmi.courier.ui.supportChat.socket.SupportChatSocketService
import com.mnasat.nashmi.courier.ui.supportChat.ui.activity.SupportSocketViewModel
import com.mnasat.nashmi.courier.utilis.CHAT_SESSION_DATA
import com.mnasat.nashmi.courier.utilis.NetworkingUtils
import com.mnasat.nashmi.courier.utilis.Parser
import com.mnasat.nashmi.model.chat_support.chat_sessions.ChatSessionsResponse
import com.mnasat.nashmi.model.chat_support.chat_sessions.Response
import com.xwray.groupie.GroupAdapter
import com.xwray.groupie.ViewHolder
import kotlinx.android.synthetic.main.fragment_support_chat_sessions.*
import java.util.*
import kotlin.collections.ArrayList


class SupportChatSessionsFragment : BaseFragment(), ChatSessionsAdapter.OnChatSessionItemClickListener, View.OnClickListener {

    private lateinit var rootView: View
    private var chatSessionAdapter = GroupAdapter<ViewHolder>()
    private lateinit var viewModel: SupportChatSessionsViewModel
    lateinit var socketViewModel: SupportSocketViewModel
    private var chatSessionList = ArrayList<Response>()


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        rootView = inflater.inflate(R.layout.fragment_support_chat_sessions, container, false)
        socketViewModel = ViewModelProviders.of(this).get(SupportSocketViewModel::class.java)
        viewModel = ViewModelProviders.of(this).get(SupportChatSessionsViewModel::class.java)
        return rootView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (Locale.getDefault().language == "ar")
            ivBack.rotationY = 180f

        ivBack.setOnClickListener(this)
        ivNew.setOnClickListener(this)
        tvCreateNewChat.setOnClickListener(this)

        requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressed = {
            activity?.finish()
        })

    }


    private fun listenReceivedMessage() {
        socketViewModel.receivedMessage.observe(viewLifecycleOwner, androidx.lifecycle.Observer { responseObject ->
            Log.d("TestingSupport ", "json "+responseObject.toString())
            val msgResponse = Parser.getSupportChatMessageFromJson(responseObject!!)
            for (i in 0 until chatSessionList.size) {
                if (chatSessionList[i].id == msgResponse.chatSessionId) {
                    chatSessionList[i].messageCount = chatSessionList[i].messageCount!!.plus(1)
                    when (msgResponse.meesageType) {
                        ChatMessageType.TEXT -> chatSessionList[i].sender = msgResponse.message
                        ChatMessageType.IMAGE -> chatSessionList[i].sender = getString(R.string.sent_image)
                        ChatMessageType.LOCATION -> chatSessionList[i].sender = getString(R.string.sent_location)
                    }
                    chatSessionList[i].status = SessionStatus.NEW_MESSAGE
                    chatSessionAdapter.notifyItemChanged(i)
                    break
                }
            }
        })
    }

    private fun listenCloseSession() {
        socketViewModel.closedSession.observe(viewLifecycleOwner, androidx.lifecycle.Observer { sessionId ->
            for (i in 0 until chatSessionList.size) {
                if (chatSessionList[i].id == sessionId) {
                    chatSessionList[i].status = SessionStatus.CLOSED
                    chatSessionAdapter.notifyItemChanged(i)
                    break
                }
            }
        })


    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)

        listenReceivedMessage()
        listenCloseSession()


        Handler().postDelayed({
            socketViewModel.listenReceiveMessage()
            socketViewModel.listenCloseSession()
        }, 400)


        initChatSessionList()
        if (NetworkingUtils.isNetworkConnected)
            viewModel.getChatSessionsList()

        observeChatSessionLiveData()
    }

    private fun observeChatSessionLiveData() {
        viewModel.chatSessionsLiveData.observe(viewLifecycleOwner, Observer {
            if (it?.response == null) return@Observer

            when {
                it.response!!.isEmpty() -> {
                    rvChatSession.visibility = View.GONE
                    emptyViewContainer.visibility = View.VISIBLE
                }
                else -> setChatSessionsData(it)
            }
        })
    }

    private fun initChatSessionList() {
        rvChatSession.apply {
            layoutManager = LinearLayoutManager(activity)
            adapter = chatSessionAdapter
        }
    }

    private fun setChatSessionsData(chatSessionsResponse: ChatSessionsResponse) {
        chatSessionList.clear()
        chatSessionAdapter.clear()
        chatSessionList.addAll(chatSessionsResponse.response as ArrayList)
        chatSessionList.map {
            chatSessionAdapter.add(ChatSessionsAdapter(it, this))
        }
        viewModel.chatSessionsLiveData.removeObservers(viewLifecycleOwner)
    }

    private fun navigateToSupportChatFragment() {
        if (!NetworkingUtils.isNetworkConnected)
            return

        try {
            Navigation.findNavController(rootView).navigate(R.id.action_supportChatSessionsFragment_to_supportChatFragment)
        } catch (ex: IllegalStateException) {
            ex.printStackTrace()
        }
    }

    override fun onClick(v: View?) {
        when (v) {
            ivBack -> activity?.finish()
            ivNew -> navigateToSupportChatFragment()
            tvCreateNewChat -> navigateToSupportChatFragment()
        }
    }

    override fun onChatSessionItemClick(position: Int) {
        if (!NetworkingUtils.isNetworkConnected)
            return

        try {
            val args = Bundle()
            args.putSerializable(CHAT_SESSION_DATA, chatSessionList[position])
            Navigation.findNavController(rootView).navigate(R.id.action_supportChatSessionsFragment_to_supportChatFragment, args)
        } catch (e: IllegalArgumentException) {
            e.printStackTrace()
        }

    }


}
