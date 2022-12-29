package base.shgardi.basestructure.wallet.di


import base.shgardi.basestructure.app_base.data.BaseApiService
import base.shgardi.basestructure.wallet.WalletRepo
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object WalletDiModule {

    @Provides
    @Singleton
    fun provideWalletRepo(baseApiService: BaseApiService) : WalletRepo= WalletRepo(baseApiService)
}