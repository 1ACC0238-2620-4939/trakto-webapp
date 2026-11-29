package pe.trako.traktoroute

import android.app.Application
import android.content.Context
import androidx.room.Room
import com.google.gson.Gson
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import pe.trako.traktoroute.features.auth.data.IamApi
import pe.trako.traktoroute.features.auth.data.SessionStore
import pe.trako.traktoroute.features.drivers.data.CachedDriverRepository
import pe.trako.traktoroute.features.drivers.data.remote.DriverApi
import pe.trako.traktoroute.features.drivers.domain.DriverRepository
import pe.trako.traktoroute.features.operations.data.OperationsApi
import pe.trako.traktoroute.features.profiles.data.CachedProfileRepository
import pe.trako.traktoroute.features.profiles.data.remote.ProfileApi
import pe.trako.traktoroute.features.profiles.domain.ProfileRepository
import pe.trako.traktoroute.features.tracking.data.RemoteTrackingRepository
import pe.trako.traktoroute.features.tracking.data.location.AndroidGpsTracker
import pe.trako.traktoroute.features.tracking.data.remote.TrackingApi
import pe.trako.traktoroute.features.tracking.domain.TrackingRepository
import pe.trako.traktoroute.features.trips.data.CachedTripRepository
import pe.trako.traktoroute.features.trips.data.remote.TripApi
import pe.trako.traktoroute.features.trips.domain.TripRepository
import pe.trako.traktoroute.features.vehicles.data.CachedVehicleRepository
import pe.trako.traktoroute.features.vehicles.data.remote.VehicleApi
import pe.trako.traktoroute.features.vehicles.domain.VehicleRepository
import pe.trako.traktoroute.shared.data.local.OverviewCacheMigration
import pe.trako.traktoroute.shared.data.local.TraktoDatabase
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class TraktoApplication : Application() {
    internal val container: AppContainer by lazy { AppContainer(this) }
}

internal class AppContainer(context: Context) {
    private val gson = Gson()
    val sessionStore = SessionStore(context)

    private val authAndHostInterceptor = Interceptor { chain ->
        val original = chain.request()
        val configuredBase = sessionStore.currentBaseUrl.toHttpUrlOrNull()
        val targetUrl = if (configuredBase != null) {
            original.url.newBuilder()
                .scheme(configuredBase.scheme)
                .host(configuredBase.host)
                .port(configuredBase.port)
                .build()
        } else {
            original.url
        }

        val builder = original.newBuilder().url(targetUrl)
        val token = sessionStore.currentToken
        if (!token.isNullOrBlank() && !original.url.encodedPath.contains("/api/v1/iam/sign-")) {
            builder.header("Authorization", "Bearer $token")
        }
        val response = chain.proceed(builder.build())
        if (response.code == 401 && !token.isNullOrBlank() && !original.url.encodedPath.contains("/api/v1/iam/")) {
            sessionStore.clearSession()
        }
        response
    }

    private val okHttp = OkHttpClient.Builder()
        .addInterceptor(authAndHostInterceptor)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.BACKEND_URL)
        .client(okHttp)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()

    private val database = Room.databaseBuilder(context, TraktoDatabase::class.java, "trakto.db")
        .addMigrations(OverviewCacheMigration(gson))
        .build()

    val iamApi: IamApi = retrofit.create(IamApi::class.java)
    val operationsApi: OperationsApi = retrofit.create(OperationsApi::class.java)
    val drivers: DriverRepository = CachedDriverRepository(retrofit.create(DriverApi::class.java), database.drivers())
    val vehicles: VehicleRepository = CachedVehicleRepository(retrofit.create(VehicleApi::class.java), database.vehicles())
    val profiles: ProfileRepository = CachedProfileRepository(retrofit.create(ProfileApi::class.java), database.profiles())
    val trips: TripRepository = CachedTripRepository(retrofit.create(TripApi::class.java), database.trips())
    val tracking: TrackingRepository = RemoteTrackingRepository(retrofit.create(TrackingApi::class.java))
    val gpsTracker = AndroidGpsTracker(context)
}
