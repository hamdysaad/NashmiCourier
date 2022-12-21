package base.shgardi.basestructure.data.finance.money_transfer

import base.shgardi.basestructure.data.finance.money_transfer.data_source.MoneyTransferRemoteDataSource
import base.shgardi.basestructure.data.finance.money_transfer.repository.MoneyTransferRepositoryImpl
import base.shgardi.basestructure.domain.finance.money_transfer.repository.MoneyTransferRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object MoneyTransferDiModule {


    @Provides
    fun provideMoneyTransferRepository(
        ds: MoneyTransferRemoteDataSource
    ): MoneyTransferRepository {
        return  MoneyTransferRepositoryImpl(ds)
    }

}