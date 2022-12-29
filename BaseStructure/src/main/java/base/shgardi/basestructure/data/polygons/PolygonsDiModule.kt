package base.shgardi.basestructure.data.polygons

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object PolygonsDiModule {

    @Provides
    fun providePolygonsRepository(
        dataSource: PolygonsRemoteDataSource
    ): PolygonsRepository {
        return PolygonsRepositoryImpl(dataSource)
    }

}