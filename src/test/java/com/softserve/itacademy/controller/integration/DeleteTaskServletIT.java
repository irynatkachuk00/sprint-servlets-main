package com.softserve.itacademy.controller.integration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.reactive.server.WebTestClient;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeleteTaskServletIT extends BaseIT {

    @Test
    @DisplayName("GET /delete-task with a stored id redirects to /tasks-list")
    void testValidGetRequest() {
        int taskId = testTasks.get(0).getId();

        client().method(HttpMethod.GET)
                .uri("/delete-task?id=" + taskId)
                .exchange()
                .expectStatus().isFound()
                .expectHeader().location("/tasks-list");
    }

    @Test
    @DisplayName("GET /delete-task with an unknown id returns 404")
    void testInvalidGetRequest() {
        int missingId = 1_000_000;

        byte[] body = client().method(HttpMethod.GET)
                .uri("/delete-task?id=" + missingId)
                .exchange()
                .expectStatus().isNotFound()
                .expectHeader().contentType("text/html;charset=UTF-8")
                .expectBody().returnResult().getResponseBody();

        assertNotNull(body, "Response body is null");
        assertTrue(new String(body).contains("Task with ID '" + missingId + "' not found!"),
                "Expected error message not found!");
    }

    private WebTestClient client() {
        return WebTestClient.bindToServer()
                .baseUrl("http://localhost:" + WEB_PORT)
                .build();
    }
}
