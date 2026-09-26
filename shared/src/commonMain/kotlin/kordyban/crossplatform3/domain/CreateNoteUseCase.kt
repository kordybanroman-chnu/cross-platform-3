package kordyban.crossplatform3.domain

import kordyban.crossplatform3.network.NetworkResult
import kordyban.crossplatform3.network.NoteRepository

class CreateNoteUseCase(
  private val repository: NoteRepository
) {
  suspend operator fun invoke(text: String, id: String?, baseUrl: String): NetworkResult<String> {
    return repository.createNote(text, id, baseUrl)
  }
}
