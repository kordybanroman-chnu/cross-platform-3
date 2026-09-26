package kordyban.crossplatform3.network

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.http.isSuccess

interface ApiService {
  suspend fun getNotes(baseUrl: String = "http://localhost:1080"): NetworkResult<List<Note>>
  suspend fun createNote(text: String, id: String? = null, baseUrl: String = "http://localhost:1080"): NetworkResult<Note>
  suspend fun updateNote(id: String, text: String, baseUrl: String = "http://localhost:1080"): NetworkResult<Note>
  suspend fun deleteNote(id: String, baseUrl: String = "http://localhost:1080"): NetworkResult<Note>
}

class ApiServiceImpl(private val client: HttpClient) : ApiService {
  override suspend fun getNotes(baseUrl: String): NetworkResult<List<Note>> {
    return try {
      val response: HttpResponse = client.get("$baseUrl/notes")
      if (response.status.isSuccess()) {
        NetworkResult.Success(response.body())
      } else {
        NetworkResult.Error("${response.status.value}: ${response.bodyAsText()}")
      }
    } catch (e: Exception) {
      NetworkResult.Error(e.message ?: "Unknown error")
    }
  }

  override suspend fun createNote(text: String, id: String?, baseUrl: String): NetworkResult<Note> {
    return try {
      val path = if (id != null) "$baseUrl/notes/$id" else "$baseUrl/notes"
      val response: HttpResponse = client.post(path) {
        contentType(ContentType.Application.Json)
        setBody(mapOf("text" to text))
      }
      if (response.status == HttpStatusCode.Created) {
        NetworkResult.Success(response.body())
      } else {
        NetworkResult.Error("${response.status.value}: ${response.bodyAsText()}")
      }
    } catch (e: Exception) {
      NetworkResult.Error(e.message ?: "Unknown error")
    }
  }

  override suspend fun updateNote(id: String, text: String, baseUrl: String): NetworkResult<Note> {
    return try {
      val response: HttpResponse = client.put("$baseUrl/notes/$id") {
        contentType(ContentType.Application.Json)
        setBody(mapOf("text" to text))
      }
      if (response.status == HttpStatusCode.OK) {
        NetworkResult.Success(response.body())
      } else {
        NetworkResult.Error("${response.status.value}: ${response.bodyAsText()}")
      }
    } catch (e: Exception) {
      NetworkResult.Error(e.message ?: "Unknown error")
    }
  }

  override suspend fun deleteNote(id: String, baseUrl: String): NetworkResult<Note> {
    return try {
      val response: HttpResponse = client.delete("$baseUrl/notes/$id")
      if (response.status == HttpStatusCode.OK) {
        NetworkResult.Success(response.body())
      } else {
        NetworkResult.Error("${response.status.value}: ${response.bodyAsText()}")
      }
    } catch (e: Exception) {
      NetworkResult.Error(e.message ?: "Unknown error")
    }
  }
}
