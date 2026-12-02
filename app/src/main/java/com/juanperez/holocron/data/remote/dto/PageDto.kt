package com.juanperez.holocron.data.remote.dto

data class PageDto<T>(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<T>
)

