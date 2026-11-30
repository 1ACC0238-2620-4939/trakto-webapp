package pe.trako.traktoroute

import android.app.Application
import android.content.Context
import androidx.room.Room
import com.google.gson.Gson
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import pe.trako.traktoroute.features.auth.data.AuthSession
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
import java.io.IOException
import pe.trako.traktoroute.shared.data.local.SessionCacheKey

class TraktoApplication : Application() {
    internal val container: AppContainer by lazy { AppContainer(this) }
}

internal class AppContainer(private val context: Context) {
    private val gson = Gson()
    val sessionStore = SessionStore(context)
    val gpsTracker = AndroidGpsTracker(context)
    private var active: SessionResources? = null

    // The sign-in client has no bearer token. All operational clients are bound
    // to the session that created them, rather than reading a new token later.
    val iamApi: IamApi = createRetrofit(null, null).create(IamApi::class.java)

    private fun createRetrofit(expected: AuthSession?, fixedBase: String?): Retrofit {
        val interceptor = Interceptor { chain ->
            val original = chain.request()
            val (base, token) = sessionStore.connectionSnapshot()
            val targetBase = fixedBase ?: base
            val expectedToken = expected?.token
            fun stillCurrent(): Boolean = sessionStore.session.value === expected &&
                sessionStore.connectionSnapshot() == (targetBase to expectedToken)
            if (!stillCurrent() || token != expectedToken) throw IOException("Session changed")
            val url = targetBase.toHttpUrlOrNull() ?: throw IOException("Invalid backend URL")
            val builder = original.newBuilder().url(original.url.newBuilder()
                .scheme(url.scheme).host(url.host).port(url.port).build())
            if (expectedToken != null) builder.header("Authorization", "Bearer $expectedToken")
            val response = chain.proceed(builder.build())
            if (!stillCurrent()) {
                response.close()
                throw IOException("Session changed")
            }
            if (response.code == 401 && expectedToken != null &&
                !original.url.encodedPath.contains("/api/v1/iam/")) {
                sessionStore.clearIfCurrent(targetBase, expectedToken)
            }
            response
        }
        val http = OkHttpClient.Builder().addInterceptor(interceptor)
            .followRedirects(false).followSslRedirects(false)
            .connectTimeout(15, TimeUnit.SECONDS).readTimeout(20, TimeUnit.SECONDS).build()
        return Retrofit.Builder().baseUrl(BuildConfig.BACKEND_URL).client(http)
            .addConverterFactory(GsonConverterFactory.create(gson)).build()
    }

    @Synchronized fun resourcesFor(session: AuthSession): SessionResources? {
        val (base, token) = sessionStore.connectionSnapshot()
        if (sessionStore.session.value !== session || token != session.token) return null
        val name = SessionCacheKey.databaseName(base, session.userId, session.organizationId, session.role, session.token)
        active?.let { if (it.owner === session && it.databaseName == name) return it }
        releaseActive()
        purgeOtherDatabases(name)
        val db = Room.databaseBuilder(context, TraktoDatabase::class.java, name)
            .addMigrations(OverviewCacheMigration(gson)).build()
        val resources = SessionResources(session, name, sessionStore, gpsTracker, createRetrofit(session, base), db)
        active = resources
        return resources
    }

    @Synchronized fun discardUnauthenticatedResources() {
        if (sessionStore.session.value != null) return
        releaseActive()
        purgeOtherDatabases(null)
    }

    private fun releaseActive() {
        gpsTracker.session.value.tripId?.let(gpsTracker::stop)
        active?.database?.close()
        active = null
    }

    private fun purgeOtherDatabases(keep: String?) {
        // Only delete this application's known caches, never unrelated databases.
        context.databaseList().filter { it != keep && SessionCacheKey.isManagedDatabase(it) }
            .forEach { context.deleteDatabase(it) }
    }
}

internal class SessionResources(
    val owner: AuthSession,
    val databaseName: String,
    val sessionStore: SessionStore,
    val gpsTracker: AndroidGpsTracker,
    retrofit: Retrofit,
    internal val database: TraktoDatabase
) {
    val iamApi: IamApi = retrofit.create(IamApi::class.java)
    val operationsApi: OperationsApi = retrofit.create(OperationsApi::class.java)
    val drivers: DriverRepository = CachedDriverRepository(retrofit.create(DriverApi::class.java), database.drivers())
    val vehicles: VehicleRepository = CachedVehicleRepository(retrofit.create(VehicleApi::class.java), database.vehicles())
    val profiles: ProfileRepository = CachedProfileRepository(retrofit.create(ProfileApi::class.java), database.profiles())
    val tripApi: TripApi = retrofit.create(TripApi::class.java)
    val trips: TripRepository = CachedTripRepository(tripApi, database.trips())
    val tracking: TrackingRepository = RemoteTrackingRepository(retrofit.create(TrackingApi::class.java))
}
