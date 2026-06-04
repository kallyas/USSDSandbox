package com.iden.ussdsandbox

import android.app.Application
import com.iden.ussdsandbox.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class UssdSandboxApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@UssdSandboxApp)
            modules(appModule)
        }
    }
}
