package ru.kater1nart.playlistmaker

import android.app.Application
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import ru.kater1nart.playlistmaker.data.di.repositoryModule
import ru.kater1nart.playlistmaker.di.presentationModule

class PlaylistApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin { androidContext(this@PlaylistApplication); modules(repositoryModule, presentationModule) }
    }
}
