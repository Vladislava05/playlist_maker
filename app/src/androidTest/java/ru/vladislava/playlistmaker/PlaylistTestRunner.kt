package ru.kater1nart.playlistmaker

import android.app.Application
import androidx.test.runner.AndroidJUnitRunner
import org.koin.core.context.loadKoinModules
import org.koin.dsl.module
import ru.kater1nart.playlistmaker.data.NetworkClient
import ru.kater1nart.playlistmaker.data.network.DemoNetworkClient

/** Public API ranking and availability must not make navigation tests flaky. */
class PlaylistTestRunner : AndroidJUnitRunner() {
    override fun callApplicationOnCreate(app: Application) {
        super.callApplicationOnCreate(app)
        loadKoinModules(module { single<NetworkClient> { DemoNetworkClient() } })
    }
}
