package kordyban.crossplatform3.viewmodel

sealed interface MainEvent {
  data class ShowError(val message: String) : MainEvent
}
