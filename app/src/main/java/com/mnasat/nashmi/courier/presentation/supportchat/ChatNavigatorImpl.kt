package com.mnasat.nashmi.courier.presentation.supportchat

import android.content.Context
import com.shgardi.basenavigation.ChatNavigator
import dagger.Module
import dagger.Provides
import dagger.Reusable
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import shgardi.order.chat.support.presentation.chat_support.ChatSupportActivity

internal class ChatNavigatorImpl: ChatNavigator{

    override fun openSupportChatActivity(context: Context, sessionId: String) {
        ChatSupportActivity.startChatSupport(context , sessionId)
    }

    override fun openChatSessions(context: Context) {
        CourierChatSessionsListActivity.start(context)
    }
}


@Module
@InstallIn(SingletonComponent::class)
object ChatNavigatorModule {
    @Provides
    @Reusable
    fun provideChatNavigator(): ChatNavigator = ChatNavigatorImpl()


}