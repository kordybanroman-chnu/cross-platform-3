package kordyban.crossplatform3.network

import kotlinx.serialization.Serializable

@Serializable
data class Note(val id: String, val text: String)