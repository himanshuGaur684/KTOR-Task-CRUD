package dev.himanshu

import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.routing
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

private val list = mutableListOf<Task>()

@OptIn(ExperimentalUuidApi::class)
fun Application.configureTaskRouting() {

    routing {
        /**
         * GET /task
         * Returns the list of all tasks currently stored in memory.
         */
        get("/task") {
            call.respond(list)
        }

        /**
         * POST /task
         * Accepts a Task object from the request body,
         * generates a new unique ID for it,
         * adds it to the in-memory list,
         * and returns the newly created Task.
         */
        post("/task") {
            val task = call.receive<Task>()
            val updateTask = task.copy(
                id = Uuid.random().toString()
            )
            list.add(updateTask)
            call.respond(updateTask)
        }

        /**
         * DELETE /task/{id}
         * Removes the task with the given ID from the list if it exists.
         * Responds with:
         * - 200 OK if the task is deleted successfully
         * - 404 Not Found if no task exists with the given ID
         * - 400 Bad Request if ID is missing from the request
         */
        delete("/task/{id}") {
            val id = call.parameters["id"]?.trim() ?: return@delete call.respond(HttpStatusCode.BadRequest)
            val task = list.find { it.id == id }
            if (task != null) {
                list.remove(task)
                call.respond(HttpStatusCode.OK)
            } else {
                call.respond(HttpStatusCode.NotFound)
            }
        }

        /**
         * PUT /task/{id}
         * Updates the details of an existing task.
         * The ID from the URL path is preserved,
         * and the rest of the task data is replaced with the incoming request body.
         * Responds with:
         * - 200 OK if update is successful
         * - 404 Not Found if no task exists with the given ID
         * - 400 Bad Request if ID is missing
         */
        put("/task/{id}") {
            val id = call.parameters["id"] ?: return@put call.respond(HttpStatusCode.BadRequest)
            val task = list.find { it.id == id }
            if (task != null) {
                val index = list.indexOf(task)
                if (index != -1) {
                    val frontEndTask = call.receive<Task>()
                    list[index] = frontEndTask.copy(id = id)
                    call.respond(HttpStatusCode.OK)
                } else {
                    call.respond(HttpStatusCode.NotFound)
                }
            } else {
                call.respond(HttpStatusCode.NotFound)
            }
        }
    }
}
