package kordyban.crossplatform3.domain

import kordyban.crossplatform3.network.NetworkResult
import kordyban.crossplatform3.network.NoteRepository

class DeleteNoteUseCase(
  private val repository: NoteRepository
) {
  suspend operator fun invoke(id: String, baseUrl: String): NetworkResult<String> {
    return repository.deleteNote(id, baseUrl)
  }
}
