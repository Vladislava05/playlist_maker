package ru.kater1nart.playlistmaker.di

import com.google.gson.Gson
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import ru.kater1nart.playlistmaker.presentation.search.SearchViewModel

import ru.kater1nart.playlistmaker.presentation.playlists.PlaylistsViewModel

val presentationModule = module {
    single { Gson() }
    viewModel { ru.kater1nart.playlistmaker.presentation.settings.ThemeViewModel(get()) }
    viewModel { PlaylistsViewModel(get(), get()) }
    viewModel { SearchViewModel(get(), get(), historyRepository = get()) }
}
