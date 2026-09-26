package kordyban.crossplatform3.viewmodel

sealed interface MainAction {
  data class UpdateAddress(val address: String) : MainAction
  data class UpdateNoteId(val id: String) : MainAction
  data class UpdateNoteText(val text: String) : MainAction
  data object GetNotes : MainAction
  data object CreateNote : MainAction
  data object UpdateNote : MainAction
  data object DeleteNote : MainAction
}
