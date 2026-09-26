package kordyban.crossplatform3.domain

import kordyban.crossplatform3.network.NetworkResult
import kordyban.crossplatform3.network.NoteRepository

class UpdateNoteUseCase(
  private val repository: NoteRepository
) {
  suspend operator fun invoke(id: String, text: String, baseUrl: String): NetworkResult<String> {
    return repository.updateNote(id, text, baseUrl)
  }
}
