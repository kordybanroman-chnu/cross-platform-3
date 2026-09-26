package kordyban.crossplatform3.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kordyban.crossplatform3.domain.CreateNoteUseCase
import kordyban.crossplatform3.domain.DeleteNoteUseCase
import kordyban.crossplatform3.domain.GetNotesUseCase
import kordyban.crossplatform3.domain.UpdateNoteUseCase
import kordyban.crossplatform3.network.onFailure
import kordyban.crossplatform3.network.onSuccess
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MainUiState(
  val isLoading: Boolean = false,
  val jsonResponse: String = "",
  val address: String = "http://localhost:1080",
  val noteId: String = "",
  val noteText: String = ""
)

class MainViewModel(
  private val getNotesUseCase: GetNotesUseCase,
  private val createNoteUseCase: CreateNoteUseCase,
  private val updateNoteUseCase: UpdateNoteUseCase,
  private val deleteNoteUseCase: DeleteNoteUseCase
) : ViewModel() {
  private val _state = MutableStateFlow(MainUiState())
  val state: StateFlow<MainUiState> = _state.asStateFlow()

  private val _events = Channel<MainEvent>(capacity = Channel.BUFFERED)
  val events: Flow<MainEvent> = _events.receiveAsFlow()

  fun onAction(action: MainAction) {
    when (action) {
      is MainAction.UpdateAddress -> _state.update { it.copy(address = action.address) }
      is MainAction.UpdateNoteId -> _state.update { it.copy(noteId = action.id) }
      is MainAction.UpdateNoteText -> _state.update { it.copy(noteText = action.text) }
      MainAction.GetNotes -> getNotes()
      MainAction.CreateNote -> createNote()
      MainAction.UpdateNote -> updateNote()
      MainAction.DeleteNote -> deleteNote()
    }
  }

  private fun setLoading() {
    _state.update { it.copy(isLoading = true, jsonResponse = "") }
  }

  private fun getNotes() {
    val baseUrl = _state.value.address
    setLoading()
    viewModelScope.launch {
      getNotesUseCase(baseUrl)
        .onSuccess { response ->
          _state.update { it.copy(isLoading = false, jsonResponse = response) }
        }
        .onFailure { message ->
          _state.update { it.copy(isLoading = false) }
          _events.trySend(MainEvent.ShowError(message))
        }
    }
  }

  private fun createNote() {
    val snapshot = _state.value
    setLoading()
    viewModelScope.launch {
      createNoteUseCase(
        text = snapshot.noteText.trim(),
        id = snapshot.noteId.trim().ifEmpty { null },
        baseUrl = snapshot.address
      )
        .onSuccess { response ->
          _state.update { it.copy(isLoading = false, jsonResponse = response) }
        }
        .onFailure { message ->
          _state.update { it.copy(isLoading = false) }
          _events.trySend(MainEvent.ShowError(message))
        }
    }
  }

  private fun updateNote() {
    val snapshot = _state.value
    setLoading()
    viewModelScope.launch {
      updateNoteUseCase(
        id = snapshot.noteId.trim(),
        text = snapshot.noteText.trim(),
        baseUrl = snapshot.address
      )
        .onSuccess { response ->
          _state.update { it.copy(isLoading = false, jsonResponse = response) }
        }
        .onFailure { message ->
          _state.update { it.copy(isLoading = false) }
          _events.trySend(MainEvent.ShowError(message))
        }
    }
  }

  private fun deleteNote() {
    val snapshot = _state.value
    setLoading()
    viewModelScope.launch {
      deleteNoteUseCase(
        id = snapshot.noteId.trim(),
        baseUrl = snapshot.address
      )
        .onSuccess { response ->
          _state.update { it.copy(isLoading = false, jsonResponse = response) }
        }
        .onFailure { message ->
          _state.update { it.copy(isLoading = false) }
          _events.trySend(MainEvent.ShowError(message))
        }
    }
  }
}
