package ru.kater1nart.playlistmaker.data

import ru.kater1nart.playlistmaker.data.dto.BaseResponse

fun interface NetworkClient { suspend fun doRequest(dto: Any): BaseResponse }
