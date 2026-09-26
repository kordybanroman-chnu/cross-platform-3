package kordyban.crossplatform3.domain

import kordyban.crossplatform3.network.NetworkResult
import kordyban.crossplatform3.network.NoteRepository

class GetNotesUseCase(
  private val repository: NoteRepository
) {
  suspend operator fun invoke(baseUrl: String): NetworkResult<String> {
    return repository.getNotes(baseUrl)
  }
}
