package kordyban.crossplatform3.network

import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

fun createHttpClient(): HttpClient {
  return HttpClient {
    install(ContentNegotiation) {
      json(Json {
        prettyPrint = true
        ignoreUnknownKeys = true
      })
    }
    install(HttpTimeout) {
      requestTimeoutMillis = 1000
      connectTimeoutMillis = 1000
      socketTimeoutMillis = 1000
    }
  }
}