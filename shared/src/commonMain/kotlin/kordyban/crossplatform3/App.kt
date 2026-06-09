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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import kordyban.crossplatform3.di.appModule
import kordyban.crossplatform3.theme.AppTheme
import kordyban.crossplatform3.viewmodel.MainViewModel
import org.koin.compose.KoinApplication
import org.koin.compose.koinInject

@Composable
fun App() {
  var idText by remember { mutableStateOf("") }
  var textText by remember { mutableStateOf("") }

  KoinApplication(application = {
    modules(appModule)
  }) {
    AppTheme {
      val viewModel: MainViewModel = koinInject()
      val state by viewModel.state.collectAsState()

      Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
      ) {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .safeContentPadding()
            .padding(16.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Button(onClick = { viewModel.getNotes() }, modifier = Modifier.weight(1f)) {
              Text("GET")
            }
            Button(
              onClick = {
                val id = idText.trim().ifEmpty { null }
                viewModel.createNote(textText.trim(), id)
              },
              modifier = Modifier.weight(1f)
            ) {
              Text("POST")
            }
            Button(
              onClick = {
                val id = idText.trim()
                val text = textText.trim()
                if (id.isNotEmpty() && text.isNotEmpty()) {
                  viewModel.updateNote(id, text)
                }
              },
              modifier = Modifier.weight(1f)
            ) {
              Text("PUT")
            }
            Button(
              onClick = { viewModel.deleteNote(idText.trim()) },
              modifier = Modifier.weight(1f)
            ) {
              Text("DELETE")
            }
          }

          Spacer(Modifier.height(12.dp))

          OutlinedTextField(
            value = state.address,
            onValueChange = { viewModel.updateAddress(it) },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Server address") },
            singleLine = true
          )

          Spacer(Modifier.height(8.dp))

          OutlinedTextField(
            value = idText,
            onValueChange = { idText = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("ID (required for PUT/DELETE, optional for POST)") },
            singleLine = true
          )

          Spacer(Modifier.height(8.dp))

          OutlinedTextField(
            value = textText,
            onValueChange = { textText = it },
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

          if (state.errorMessage.isNotEmpty()) {
            Text(
              text = state.errorMessage,
              color = MaterialTheme.colorScheme.error,
              fontFamily = FontFamily.Monospace,
              modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
            )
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

private fun prettifyResponse(text: String): String {
  return text
    .replace(Regex("""^\["""), "[\n")
    .replace(Regex("""\]$"""), "\n]")
    .replace(Regex("""([^\\])"\},"""), "$1\"},\n")
}