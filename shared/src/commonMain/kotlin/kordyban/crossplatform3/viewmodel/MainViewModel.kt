package kordyban.crossplatform3.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kordyban.crossplatform3.network.NetworkResult
import kordyban.crossplatform3.network.NoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MainUiState(
  val isLoading: Boolean = false,
  val jsonResponse: String = "",
  val errorMessage: String = "",
  val address: String = "http://localhost:1080"
)

class MainViewModel(
  private val repository: NoteRepository
) : ViewModel() {
  private val _state = MutableStateFlow(MainUiState())
  val state: StateFlow<MainUiState> = _state.asStateFlow()

  fun updateAddress(address: String) {
    _state.update { it.copy(address = address) }
  }

  fun getNotes() {
    viewModelScope.launch {
      val baseUrl = _state.value.address
      _state.update { it.copy(isLoading = true, jsonResponse = "", errorMessage = "") }
      when (val result = repository.getNotes(baseUrl)) {
        is NetworkResult.Success -> _state.update {
          it.copy(isLoading = false, jsonResponse = result.data)
        }

        is NetworkResult.Error -> _state.update {
          it.copy(isLoading = false, errorMessage = result.message)
        }

        is NetworkResult.Loading -> {}
      }
    }
  }

  fun createNote(text: String, id: String? = null) {
    viewModelScope.launch {
      val baseUrl = _state.value.address
      _state.update { it.copy(isLoading = true, jsonResponse = "", errorMessage = "") }
      when (val result = repository.createNote(text, id, baseUrl)) {
        is NetworkResult.Success -> _state.update {
          it.copy(isLoading = false, jsonResponse = result.data)
        }

        is NetworkResult.Error -> _state.update {
          it.copy(isLoading = false, errorMessage = result.message)
        }

        is NetworkResult.Loading -> {}
      }
    }
  }

  fun updateNote(id: String, text: String) {
    viewModelScope.launch {
      val baseUrl = _state.value.address
      _state.update { it.copy(isLoading = true, jsonResponse = "", errorMessage = "") }
      when (val result = repository.updateNote(id, text, baseUrl)) {
        is NetworkResult.Success -> _state.update {
          it.copy(isLoading = false, jsonResponse = result.data)
        }

        is NetworkResult.Error -> _state.update {
          it.copy(isLoading = false, errorMessage = result.message)
        }

        is NetworkResult.Loading -> {}
      }
    }
  }

  fun deleteNote(id: String) {
    viewModelScope.launch {
      val baseUrl = _state.value.address
      _state.update { it.copy(isLoading = true, jsonResponse = "", errorMessage = "") }
      when (val result = repository.deleteNote(id, baseUrl)) {
        is NetworkResult.Success -> _state.update {
          it.copy(isLoading = false, jsonResponse = result.data)
        }

        is NetworkResult.Error -> _state.update {
          it.copy(isLoading = false, errorMessage = result.message)
        }

        is NetworkResult.Loading -> {}
      }
    }
  }
}