package base.shgardi.basestructure.data.general_config

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object GeneralConfigDiModule {

    @Provides
    fun provideGeneralConfigRepo(
        generalConfigSingle: GeneralConfigSingle
    ): GeneralConfigRepository {
        return GeneralConfigRepositoryImpl(generalConfigSingle)
    }

}