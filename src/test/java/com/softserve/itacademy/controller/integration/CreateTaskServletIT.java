package com.softserve.itacademy.controller.integration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.function.BodyInserters;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CreateTaskServletIT extends BaseIT {

    @Test
    @DisplayName("GET /create-task should display the create task form")
    void testGetRequest() {
        byte[] body = client().method(HttpMethod.GET)
                .uri("/create-task")
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType("text/html;charset=UTF-8")
                .expectBody().returnResult().getResponseBody();

        assertNotNull(body, "Response body is null");
        String page = new String(body);
        assertTrue(page.contains("name=\"title\""), "Title field is missing");
        assertTrue(page.contains("LOW") && page.contains("MEDIUM") && page.contains("HIGH"),
                "Priority options LOW, MEDIUM and HIGH are missing");
    }

    @Test
    @DisplayName("POST /create-task should create task and redirect to /tasks-list")
    void testValidPostRequest() {
        client().method(HttpMethod.POST)
                .uri("/create-task")
                .header("Content-Type", "application/x-www-form-urlencoded")
                .body(BodyInserters.fromFormData("title", "Unique Task " + System.currentTimeMillis())
                        .with("priority", "HIGH"))
                .exchange()
                .expectStatus().isFound()
                .expectHeader().location("/tasks-list");
    }

    @Test
    @DisplayName("POST /create-task should display error for duplicate title")
    void testInvalidPostRequest() {
        byte[] body = client().method(HttpMethod.POST)
                .uri("/create-task")
                .header("Content-Type", "application/x-www-form-urlencoded")
                .body(BodyInserters.fromFormData("title", testTasks.get(0).getTitle())
                        .with("priority", "LOW"))
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType("text/html;charset=UTF-8")
                .expectBody().returnResult().getResponseBody();

        assertNotNull(body, "Response body is null");
        assertTrue(new String(body).contains("Task with a given name already exists!"),
                "Expected duplicate title error message not found!");
    }

    private WebTestClient client() {
        return WebTestClient.bindToServer()
                .baseUrl("http://localhost:" + WEB_PORT)
                .build();
    }
}
