package kordyban.crossplatform3.network

import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

private val notesJson = Json {
  prettyPrint = true
  ignoreUnknownKeys = true
}

interface NoteRepository {
  suspend fun getNotes(baseUrl: String = "http://localhost:1080"): NetworkResult<String>
  suspend fun createNote(text: String, id: String? = null, baseUrl: String = "http://localhost:1080"): NetworkResult<String>
  suspend fun updateNote(id: String, text: String, baseUrl: String = "http://localhost:1080"): NetworkResult<String>
  suspend fun deleteNote(id: String, baseUrl: String = "http://localhost:1080"): NetworkResult<String>
}

class NoteRepositoryImpl(private val api: ApiService) : NoteRepository {
  override suspend fun getNotes(baseUrl: String): NetworkResult<String> =
    api.getNotes(baseUrl).map { notes ->
      notesJson.encodeToString(ListSerializer(Note.serializer()), notes)
    }

  override suspend fun createNote(text: String, id: String?, baseUrl: String): NetworkResult<String> =
    api.createNote(text, id, baseUrl).map { note ->
      notesJson.encodeToString(Note.serializer(), note)
    }

  override suspend fun updateNote(id: String, text: String, baseUrl: String): NetworkResult<String> =
    api.updateNote(id, text, baseUrl).map { note ->
      notesJson.encodeToString(Note.serializer(), note)
    }

  override suspend fun deleteNote(id: String, baseUrl: String): NetworkResult<String> =
    api.deleteNote(id, baseUrl).map { note ->
      notesJson.encodeToString(Note.serializer(), note)
    }
}
