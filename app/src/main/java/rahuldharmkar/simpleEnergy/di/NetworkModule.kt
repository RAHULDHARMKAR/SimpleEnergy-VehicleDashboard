package rahuldharmkar.simpleEnergy.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import rahuldharmkar.simpleEnergy.data.ApiRepository
import rahuldharmkar.simpleEnergy.data.MockVehicleInterceptor
import rahuldharmkar.simpleEnergy.data.VehicleApi
import rahuldharmkar.simpleEnergy.domain.VehicleRepository
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object NetworkModule {
    @Provides
    @Singleton
    fun client(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .callTimeout(20, TimeUnit.SECONDS)
        .addInterceptor(MockVehicleInterceptor())
        .build()

    @Provides
    @Singleton
    fun api(client: OkHttpClient): VehicleApi = Retrofit.Builder()
        .baseUrl("https://mock.invalid/")
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(VehicleApi::class.java)

    @Provides
    @Singleton
    fun repository(api: VehicleApi): VehicleRepository = ApiRepository(api)
}
