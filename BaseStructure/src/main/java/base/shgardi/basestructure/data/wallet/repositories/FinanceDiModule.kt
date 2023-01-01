package base.shgardi.basestructure.data.wallet.repositories

import base.shgardi.basestructure.data.chat.datasources.RemoteFinanceDataSource
import base.shgardi.basestructure.domain.repositories.FinanceRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object FinanceDiModule {

    @Provides
    @Singleton
    fun provideFinanceRepository(
        dataSource: RemoteFinanceDataSource
    ): FinanceRepository {
        return FinanceDataRepository(
            dataSource
        )
    }

}