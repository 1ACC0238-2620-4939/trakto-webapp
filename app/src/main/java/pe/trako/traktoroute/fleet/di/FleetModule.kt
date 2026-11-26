package pe.trako.traktoroute.fleet.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import pe.trako.traktoroute.fleet.data.remote.DriverApi
import pe.trako.traktoroute.fleet.data.remote.VehicleApi
import pe.trako.traktoroute.fleet.data.repositories.DriverRepositoryImpl
import pe.trako.traktoroute.fleet.data.repositories.VehicleRepositoryImpl
import pe.trako.traktoroute.fleet.domain.repositories.DriverRepository
import pe.trako.traktoroute.fleet.domain.repositories.VehicleRepository
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class FleetModule {

    companion object {
        @Provides
        @Singleton
        fun provideVehicleApi(retrofit: Retrofit): VehicleApi =
            retrofit.create(VehicleApi::class.java)

        @Provides
        @Singleton
        fun provideDriverApi(retrofit: Retrofit): DriverApi =
            retrofit.create(DriverApi::class.java)
    }

    @Binds
    @Singleton
    abstract fun bindVehicleRepository(impl: VehicleRepositoryImpl): VehicleRepository

    @Binds
    @Singleton
    abstract fun bindDriverRepository(impl: DriverRepositoryImpl): DriverRepository
}