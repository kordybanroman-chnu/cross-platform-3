package kordyban.crossplatform3

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kordyban.crossplatform3.di.appModule
import kordyban.crossplatform3.theme.AppTheme
import kordyban.crossplatform3.viewmodel.MainAction
import kordyban.crossplatform3.viewmodel.MainEvent
import kordyban.crossplatform3.viewmodel.MainViewModel
import kordyban.crossplatform3.viewmodel.ObserveEvents
import kotlinx.coroutines.launch
import org.koin.compose.KoinApplication
import org.koin.compose.koinInject

@Composable
fun App() {
  KoinApplication(application = {
    modules(appModule)
  }) {
    AppTheme {
      val viewModel: MainViewModel = koinInject()
      val state by viewModel.state.collectAsStateWithLifecycle()
      val snackbarHostState = remember { SnackbarHostState() }
      val scope = rememberCoroutineScope()

      ObserveEvents(viewModel.events) { event ->
        when (event) {
          is MainEvent.ShowError -> {
            scope.launch {
              snackbarHostState.showSnackbar(event.message)
            }
          }
        }
      }

      Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
      ) {
        Scaffold(
          snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { padding ->
          Column(
            modifier = Modifier
              .fillMaxSize()
              .safeContentPadding()
              .padding(padding)
              .padding(16.dp)
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Button(
                onClick = { viewModel.onAction(MainAction.GetNotes) },
                modifier = Modifier.weight(1f)
              ) {
                Text("GET")
              }
              Button(
                onClick = { viewModel.onAction(MainAction.CreateNote) },
                modifier = Modifier.weight(1f)
              ) {
                Text("POST")
              }
              Button(
                onClick = { viewModel.onAction(MainAction.UpdateNote) },
                modifier = Modifier.weight(1f)
              ) {
                Text("PUT")
              }
              Button(
                onClick = { viewModel.onAction(MainAction.DeleteNote) },
                modifier = Modifier.weight(1f)
              ) {
                Text("DELETE")
              }
            }

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
              value = state.address,
              onValueChange = { viewModel.onAction(MainAction.UpdateAddress(it)) },
              modifier = Modifier.fillMaxWidth(),
              placeholder = { Text("Server address") },
              singleLine = true
            )

            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
              value = state.noteId,
              onValueChange = { viewModel.onAction(MainAction.UpdateNoteId(it)) },
              modifier = Modifier.fillMaxWidth(),
              placeholder = { Text("ID (required for PUT/DELETE, optional for POST)") },
              singleLine = true
            )

            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
              value = state.noteText,
              onValueChange = { viewModel.onAction(MainAction.UpdateNoteText(it)) },
              modifier = Modifier.fillMaxWidth(),
              placeholder = { Text("Text (required for POST/PUT)") },
              singleLine = false,
              minLines = 2,
              maxLines = 4
            )

            Spacer(Modifier.height(12.dp))

            if (state.isLoading) {
              Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
              ) {
                CircularProgressIndicator()
              }
            }

            if (state.jsonResponse.isNotEmpty()) {
              Text(
                text = prettifyResponse(state.jsonResponse),
                fontFamily = FontFamily.Monospace,
                modifier = Modifier
                  .fillMaxWidth()
                  .verticalScroll(rememberScrollState())
              )
            }
          }
        }
      }
    }
  }
}

private fun prettifyResponse(text: String): String {
  return text
    .replace(Regex("""^\["""), "[\n")
    .replace(Regex("""\]$"""), "\n]")
    .replace(Regex("""([^\\])"\},"""), "$1\"},\n")
}
