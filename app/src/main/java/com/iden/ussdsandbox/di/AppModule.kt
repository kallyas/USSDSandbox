package com.iden.ussdsandbox.di

import androidx.room.Room
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.iden.ussdsandbox.data.local.SettingsStore
import com.iden.ussdsandbox.data.local.UssdDatabase
import com.iden.ussdsandbox.data.network.UssdNetworkClient
import com.iden.ussdsandbox.data.parser.UssdParserFactory
import com.iden.ussdsandbox.data.repository.ConfigRepository
import com.iden.ussdsandbox.data.repository.UssdRepository
import com.iden.ussdsandbox.ui.UssdViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import java.util.concurrent.TimeUnit

/** The single Koin graph wiring data, network and presentation layers together. */
val appModule = module {

    single<Gson> { GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create() }

    single<CoroutineDispatcher> { Dispatchers.IO }

    single<OkHttpClient> {
        val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY }
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()
    }

    // Persistence
    single<UssdDatabase> {
        Room.databaseBuilder(androidContext(), UssdDatabase::class.java, UssdDatabase.NAME)
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }
    single { get<UssdDatabase>().targetConfigDao() }
    single { get<UssdDatabase>().mockProfileDao() }
    single { get<UssdDatabase>().macroDao() }
    single { SettingsStore(androidContext(), get()) }

    // Core services
    single { UssdParserFactory(get()) }
    single { UssdNetworkClient(get(), get()) }
    single { UssdRepository(get(), get()) }
    single { ConfigRepository(get(), get(), get()) }

    // Presentation
    viewModel { UssdViewModel(get(), get(), get()) }
}
