package com.mnasat.nashmi.courier.socket

import com.mnasat.nashmi.courier.R
import com.shgardi.basecore.App
import com.shgardi.socket.foreground_service.SocketForegroundService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

class SocketForegroundServiceImpl(val app : App): SocketForegroundService {
    override fun getTitle(): String {
        return app.getString(R.string.app_name)
    }

    override fun getContent(): String {
        return app.getString(R.string.socket_service_content)
    }

    override fun getSmallIcon(): Int {
       return R.mipmap.ic_launcher
    }
}



@Module
@InstallIn(SingletonComponent::class)
class SocketForegroundServiceModule(){


    @Provides
    fun provideSocketForegroundService(app: App) : SocketForegroundService= SocketForegroundServiceImpl(app)

}
