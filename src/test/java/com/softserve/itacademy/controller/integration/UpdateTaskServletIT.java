package com.softserve.itacademy.controller.integration;

import com.softserve.itacademy.model.Task;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.function.BodyInserters;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UpdateTaskServletIT extends BaseIT {

    @Test
    @DisplayName("GET /edit-task shows the current task in the form")
    void testValidGetRequest() {
        Task task = testTasks.get(0);

        byte[] body = client().method(HttpMethod.GET)
                .uri("/edit-task?id=" + task.getId())
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType("text/html;charset=UTF-8")
                .expectBody().returnResult().getResponseBody();

        assertNotNull(body, "Response body is null");
        String page = new String(body);
        assertTrue(page.contains("Edit existing Task"), "Expected page title not found!");
        assertTrue(page.contains(task.getTitle()), "Form is not filled with the task title");
        assertTrue(page.contains("name=\"id\""), "Hidden id field is missing");
        assertTrue(page.contains(String.valueOf(task.getId())), "Task id is missing from the form");
    }

    @Test
    @DisplayName("POST /edit-task updates the task and redirects to /tasks-list")
    void testValidPostRequest() {
        int taskId = testTasks.get(0).getId();

        client().method(HttpMethod.POST)
                .uri("/edit-task")
                .header("Content-Type", "application/x-www-form-urlencoded")
                .body(BodyInserters.fromFormData("id", String.valueOf(taskId))
                        .with("title", "Updated Task")
                        .with("priority", "HIGH"))
                .exchange()
                .expectStatus().isFound()
                .expectHeader().location("/tasks-list");
    }

    @Test
    @DisplayName("GET /edit-task with an unknown id returns 404")
    void testInvalidGetRequest() {
        int missingId = 1_000_000;

        byte[] body = client().method(HttpMethod.GET)
                .uri("/edit-task?id=" + missingId)
                .exchange()
                .expectStatus().isNotFound()
                .expectHeader().contentType("text/html;charset=UTF-8")
                .expectBody().returnResult().getResponseBody();

        assertNotNull(body, "Response body is null");
        assertTrue(new String(body).contains("Task with ID '" + missingId + "' not found!"),
                "Expected error message not found!");
    }

    @Test
    @DisplayName("POST /edit-task shows an error when the new title is already used")
    void testInvalidPostRequest() {
        int taskId = testTasks.get(0).getId();

        byte[] body = client().method(HttpMethod.POST)
                .uri("/edit-task")
                .header("Content-Type", "application/x-www-form-urlencoded")
                .body(BodyInserters.fromFormData("id", String.valueOf(taskId))
                        .with("title", testTasks.get(1).getTitle())
                        .with("priority", "MEDIUM"))
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType("text/html;charset=UTF-8")
                .expectBody().returnResult().getResponseBody();

        assertNotNull(body, "Response body is null");
        String page = new String(body);
        assertTrue(page.contains("Edit existing Task"), "Duplicate title should stay on the edit page");
        assertTrue(page.contains("Task with a given name already exists!"),
                "Expected duplicate title error message not found!");
    }

    private WebTestClient client() {
        return WebTestClient.bindToServer()
                .baseUrl("http://localhost:" + WEB_PORT)
                .build();
    }
}
