package kordyban.crossplatform3.server

import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.cors.routing.CORS
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.routing
import kotlinx.serialization.Serializable
import java.time.Instant
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

@Serializable
data class Note(val id: String, val text: String)

@Serializable
data class NoteText(val text: String)

private val notes = ConcurrentHashMap<String, Note>()

fun main() {
  println("Server started on http://localhost:1080")
  embeddedServer(Netty, port = 1080) {
    install(ContentNegotiation) {
      json()
    }
    install(CORS) {
      allowMethod(HttpMethod.Options)
      allowMethod(HttpMethod.Get)
      allowMethod(HttpMethod.Post)
      allowMethod(HttpMethod.Put)
      allowMethod(HttpMethod.Delete)
      allowHeader(HttpHeaders.ContentType)
      anyHost()
    }
    routing {
      get("/notes") {
        println("[${Instant.now()}] GET /notes")
        call.respond(notes.values.toList())
      }
      post("/notes") {
        val body = call.receive<NoteText>()
        val id = UUID.randomUUID().toString()
        val note = Note(id, body.text)
        notes[id] = note
        println("[${Instant.now()}] POST /notes -> created $id")
        call.respond(HttpStatusCode.Created, note)
      }
      post("/notes/{id}") {
        val id = call.parameters["id"]
          ?: return@post call.respondText("Missing id", status = HttpStatusCode.BadRequest)
        if (notes.containsKey(id)) {
          println("[${Instant.now()}] POST /notes/$id -> conflict")
          call.respondText(
            "Note with id $id already exists",
            status = HttpStatusCode.Conflict
          )
        } else {
          val body = call.receive<NoteText>()
          val note = Note(id, body.text)
          notes[id] = note
          println("[${Instant.now()}] POST /notes/$id -> created")
          call.respond(HttpStatusCode.Created, note)
        }
      }
      put("/notes/{id}") {
        val id = call.parameters["id"]
          ?: return@put call.respondText("Missing id", status = HttpStatusCode.BadRequest)
        if (notes.containsKey(id)) {
          val body = call.receive<NoteText>()
          val updated = Note(id, body.text)
          notes[id] = updated
          println("[${Instant.now()}] PUT /notes/$id -> updated")
          call.respond(HttpStatusCode.OK, updated)
        } else {
          println("[${Instant.now()}] PUT /notes/$id -> not found")
          call.respondText(
            "Note with id $id not found",
            status = HttpStatusCode.NotFound
          )
        }
      }
      delete("/notes/{id}") {
        val id = call.parameters["id"]
          ?: return@delete call.respondText(
            "Missing id parameter",
            status = HttpStatusCode.BadRequest
          )
        val removed = notes.remove(id)
        if (removed != null) {
          println("[${Instant.now()}] DELETE /notes/$id -> removed")
          call.respond(HttpStatusCode.OK, removed)
        } else {
          println("[${Instant.now()}] DELETE /notes/$id -> not found")
          call.respondText(
            "Note with id $id not found",
            status = HttpStatusCode.NotFound
          )
        }
      }
    }
  }.start(wait = true)
}