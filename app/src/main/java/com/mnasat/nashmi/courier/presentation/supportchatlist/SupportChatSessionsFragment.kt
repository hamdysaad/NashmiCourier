package com.mnasat.nashmi.courier.presentation.supportchatlist


import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.ViewDataBinding
import androidx.fragment.app.viewModels
import androidx.navigation.Navigation
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.models.responses.ChatSessionsResponse
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseAFragment
import com.mnasat.nashmi.courier.presentation.models.ChatMessageType
import com.mnasat.nashmi.courier.presentation.models.SessionStatus
import com.mnasat.nashmi.courier.presentation.supportchat.SupportSocketViewModel
import com.mnasat.nashmi.courier.presentation.utiles.CHAT_SESSION_DATA
import com.mnasat.nashmi.courier.presentation.utiles.NetworkingUtils
import com.mnasat.nashmi.courier.presentation.utiles.Parser
import com.xwray.groupie.GroupAdapter
import com.xwray.groupie.ViewHolder
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class SupportChatSessionsFragment : CourierAppBaseAFragment<ViewDataBinding>(),
    ChatSessionsAdapter.OnChatSessionItemClickListener, View.OnClickListener {

    private lateinit var rootView: View
    private var chatSessionAdapter = GroupAdapter<ViewHolder>()
    private val viewModel by viewModels<SupportChatSessionsViewModel>()

    val socketViewModel: SupportSocketViewModel by viewModels()

    private var chatSessionList = ArrayList<ChatSessionsResponse>()


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        rootView = inflater.inflate(R.layout.fragment_support_chat_sessions, container, false)
        return rootView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
//        if (Locale.getDefault().language == "ar")
//            ivBack.rotationY = 180f
//
//        ivBack.setOnClickListener(this)
//        ivNew.setOnClickListener(this)
//        tvCreateNewChat.setOnClickListener(this)
//
//        requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressed = {
//            activity?.finish()
//        })

    }


    private fun listenReceivedMessage() {
        socketViewModel.receivedMessage.observe(
            viewLifecycleOwner,
            androidx.lifecycle.Observer { responseObject ->
                Log.d("TestingSupport ", "json " + responseObject.toString())
                val msgResponse = Parser.getSupportChatMessageFromJson(responseObject!!)
                for (i in 0 until chatSessionList.size) {
                    if (chatSessionList[i].id == msgResponse.chatSessionId) {
                        chatSessionList[i].messageCount = chatSessionList[i].messageCount!!.plus(1)
                        when (msgResponse.meesageType) {
                            ChatMessageType.TEXT -> chatSessionList[i].sender = msgResponse.message
                            ChatMessageType.IMAGE -> chatSessionList[i].sender =
                                getString(R.string.sent_image)
                            ChatMessageType.LOCATION -> chatSessionList[i].sender =
                                getString(R.string.sent_location)
                        }
                        chatSessionList[i].status = SessionStatus.NEW_MESSAGE
                        chatSessionAdapter.notifyItemChanged(i)
                        break
                    }
                }
            })
    }

    private fun listenCloseSession() {
        socketViewModel.closedSession.observe(
            viewLifecycleOwner,
            androidx.lifecycle.Observer { sessionId ->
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
//        viewModel.chatSessionsLiveData.observe(viewLifecycleOwner) {
//            when (it.status) {
//                Status.LOADING ->
//                    loading.visibility = View.VISIBLE
//                Status.SUCCESS ->
//                    handleChatSessionsList(it.data)
//                else -> {
//                    loading.visibility = View.GONE
//                    ToastUtils.showErrorToast(
//                        requireActivity(),
//                        it.message ?: getText(R.string.anErrorOccured).toString()
//                    )
//                }
//            }
//
//        }
    }

    private fun handleChatSessionsList(chatSessionsResponse: List<ChatSessionsResponse>?) {
//        loading.visibility = View.GONE
//        if (chatSessionsResponse!!.isEmpty()) {
//            rvChatSession.visibility = View.GONE
//            emptyViewContainer.visibility = View.VISIBLE
//        } else setChatSessionsData(chatSessionsResponse)
    }

    private fun initChatSessionList() {
//        rvChatSession.apply {
//            layoutManager = LinearLayoutManager(activity)
//            adapter = chatSessionAdapter
//        }
    }

    private fun setChatSessionsData(getChatSessionsResponse: List<ChatSessionsResponse>?) {
        chatSessionList.clear()
        chatSessionAdapter.clear()
        getChatSessionsResponse?.let { chatSessionList.addAll(it) }
        chatSessionList.map {
            chatSessionAdapter.add(ChatSessionsAdapter(it, this))
        }
    }

    private fun navigateToSupportChatFragment() {
        if (!NetworkingUtils.isNetworkConnected)
            return

        try {
            Navigation.findNavController(rootView)
                .navigate(R.id.action_supportChatSessionsFragment_to_supportChatFragment)
        } catch (ex: IllegalStateException) {
            ex.printStackTrace()
        }
    }

    override fun onClick(v: View?) {
//        when (v) {
//            ivBack -> activity?.finish()
//            ivNew -> navigateToSupportChatFragment()
//            tvCreateNewChat -> navigateToSupportChatFragment()
//        }
    }

    override fun onChatSessionItemClick(position: Int) {
        if (!NetworkingUtils.isNetworkConnected)
            return

        try {
            val args = Bundle()
            args.putSerializable(CHAT_SESSION_DATA, chatSessionList[position])
            Navigation.findNavController(rootView)
                .navigate(R.id.action_supportChatSessionsFragment_to_supportChatFragment, args)
        } catch (e: IllegalArgumentException) {
            e.printStackTrace()
        }

    }

    override val layoutRes: Int
        get() = TODO("Not yet implemented")

    override fun initUI(savedInstanceState: Bundle?) {
        TODO("Not yet implemented")
    }


}
