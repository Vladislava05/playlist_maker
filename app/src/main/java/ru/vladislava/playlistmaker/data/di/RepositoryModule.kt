package ru.kater1nart.playlistmaker.data.di

import org.koin.dsl.module
import ru.kater1nart.playlistmaker.data.NetworkClient
import ru.kater1nart.playlistmaker.data.network.RetrofitNetworkClient
import ru.kater1nart.playlistmaker.data.network.ITunesApiService
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import ru.kater1nart.playlistmaker.data.repository.TracksRepositoryImpl
import ru.kater1nart.playlistmaker.domain.api.TracksRepository

import ru.kater1nart.playlistmaker.data.LibraryStorage
import ru.kater1nart.playlistmaker.data.SearchHistoryStorage
import ru.kater1nart.playlistmaker.data.database.AppDatabase
import ru.kater1nart.playlistmaker.data.database.RoomLibraryStorage
import ru.kater1nart.playlistmaker.data.preferences.SearchHistoryPreferences
import ru.kater1nart.playlistmaker.data.preferences.playlistPreferences
import androidx.room.Room
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import org.koin.android.ext.koin.androidContext
import ru.kater1nart.playlistmaker.data.repository.SearchHistoryRepositoryImpl
import ru.kater1nart.playlistmaker.domain.api.SearchHistoryRepository

import ru.kater1nart.playlistmaker.domain.api.PlaylistsRepository
import ru.kater1nart.playlistmaker.domain.api.TracksLibraryRepository
import ru.kater1nart.playlistmaker.data.repository.PlaylistsRepositoryImpl

val repositoryModule = module {
    single<ru.kater1nart.playlistmaker.domain.api.ThemeRepository> { ru.kater1nart.playlistmaker.data.preferences.ThemePreferences(get()) }
    single<ru.kater1nart.playlistmaker.domain.api.CoverImageImporter> { ru.kater1nart.playlistmaker.data.files.LocalCoverImageImporter(androidContext(), get()) }
    single { Room.databaseBuilder(androidContext(), AppDatabase::class.java, "playlist_maker.db").build() }
    single<LibraryStorage> { RoomLibraryStorage(get()) }
    single<DataStore<Preferences>> { androidContext().playlistPreferences }
    single<SearchHistoryStorage> { SearchHistoryPreferences(get()) }
    single<SearchHistoryRepository> { SearchHistoryRepositoryImpl(get()) }
    single<ITunesApiService> {
        Retrofit.Builder().baseUrl("https://itunes.apple.com/")
            .addConverterFactory(GsonConverterFactory.create()).build().create(ITunesApiService::class.java)
    }
    single<NetworkClient> { RetrofitNetworkClient(get()) }
    single { TracksRepositoryImpl(get(), get()) }
    single<TracksRepository> { get<TracksRepositoryImpl>() }
    single<TracksLibraryRepository> { get<TracksRepositoryImpl>() }
    single<PlaylistsRepository> { PlaylistsRepositoryImpl(get()) }
}
