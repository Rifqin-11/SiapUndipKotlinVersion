package com.undip.siapschedule.di

import android.content.Context
import androidx.room.Room
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.undip.siapschedule.data.local.*
import com.undip.siapschedule.data.remote.ApiService
import com.undip.siapschedule.data.remote.AuthInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    // Next.js API Base URL - Production Ready!
    // Your Next.js app is already deployed at: https://schedule.rifqinaufal11.studio/

    // PRODUCTION (Default - recommended)
    private const val BASE_URL = "https://schedule.rifqinaufal11.studio/"

    // LOCAL TESTING OPTIONS (uncomment if needed for development):

    // Option 1: For Android Emulator (localhost Next.js)
    // Start Next.js with: npm run dev
    // private const val BASE_URL = "http://10.0.2.2:3000/"

    // Option 2: For Physical Device (replace XXX with your computer's IP)
    // Find IP: Run 'ipconfig' in PowerShell
    // Start Next.js with: npm run dev
    // private const val BASE_URL = "http://192.168.1.XXX:3000/"

    @Provides
    @Singleton
    fun provideGson(): Gson {
        return GsonBuilder()
            .setLenient()
            .create()
    }

    @Provides
    @Singleton
    fun provideLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }

    @Provides
    @Singleton
    fun provideAuthInterceptor(tokenManager: TokenManager): AuthInterceptor {
        return AuthInterceptor(tokenManager)
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        authInterceptor: AuthInterceptor,
        loggingInterceptor: HttpLoggingInterceptor
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient, gson: Gson): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    @Provides
    @Singleton
    fun provideApiService(retrofit: Retrofit): ApiService {
        return retrofit.create(ApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideSiapDatabase(@ApplicationContext context: Context): SiapDatabase {
        return Room.databaseBuilder(
            context,
            SiapDatabase::class.java,
            "siap_schedule_db"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun provideUserDao(database: SiapDatabase): UserDao {
        return database.userDao()
    }

    @Provides
    @Singleton
    fun provideSubjectDao(database: SiapDatabase): SubjectDao {
        return database.subjectDao()
    }

    @Provides
    @Singleton
    fun provideTaskDao(database: SiapDatabase): TaskDao {
        return database.taskDao()
    }

    @Provides
    @Singleton
    fun provideTokenManager(@ApplicationContext context: Context): TokenManager {
        return TokenManager(context)
    }
}
