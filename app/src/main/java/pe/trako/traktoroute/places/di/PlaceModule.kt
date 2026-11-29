package pe.trako.traktoroute.places.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import pe.trako.traktoroute.core.data.database.AppDatabase
import pe.trako.traktoroute.places.data.local.PlaceDao
import pe.trako.traktoroute.places.data.repositories.PlaceRepositoryImpl
import pe.trako.traktoroute.places.domain.repositories.PlaceRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class PlaceModule {

    companion object {
        // Igual que FleetModule saca VehicleApi de Retrofit, aquí sacamos el DAO de la BD
        @Provides
        @Singleton
        fun providePlaceDao(database: AppDatabase): PlaceDao =
            database.placeDao()
    }

    @Binds
    @Singleton
    abstract fun bindPlaceRepository(impl: PlaceRepositoryImpl): PlaceRepository
}