package pe.trako.traktoroute.tracking.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import pe.trako.traktoroute.tracking.data.location.DeviceLocationProvider
import pe.trako.traktoroute.tracking.data.remote.TrackingApi
import pe.trako.traktoroute.tracking.data.repositories.TrackingRepositoryImpl
import pe.trako.traktoroute.tracking.domain.repositories.TrackingRepository
import pe.trako.traktoroute.tracking.domain.services.LocationProvider
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class TrackingModule {

    companion object {
        @Provides
        @Singleton
        fun provideTrackingApi(retrofit: Retrofit): TrackingApi =
            retrofit.create(TrackingApi::class.java)
    }

    @Binds
    @Singleton
    abstract fun bindTrackingRepository(impl: TrackingRepositoryImpl): TrackingRepository

    @Binds
    @Singleton
    abstract fun bindLocationProvider(impl: DeviceLocationProvider): LocationProvider
}