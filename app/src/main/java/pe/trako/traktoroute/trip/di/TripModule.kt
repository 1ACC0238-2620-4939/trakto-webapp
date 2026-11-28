package pe.trako.traktoroute.trip.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import pe.trako.traktoroute.trip.data.remote.TripApi
import pe.trako.traktoroute.trip.data.repositories.TripRepositoryImpl
import pe.trako.traktoroute.trip.domain.repositories.TripRepository
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class TripModule {

    companion object {
        @Provides
        @Singleton
        fun provideTripApi(retrofit: Retrofit): TripApi =
            retrofit.create(TripApi::class.java)
    }

    @Binds
    @Singleton
    abstract fun bindTripRepository(impl: TripRepositoryImpl): TripRepository
}