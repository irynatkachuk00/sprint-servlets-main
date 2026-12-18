package com.softserve.itacademy.controller.integration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.reactive.server.WebTestClient;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HomeServletIT extends BaseIT {

    @Test
    @DisplayName("GET / should display the home page")
    void testRootPath() {
        byte[] body = client().method(HttpMethod.GET)
                .uri("/")
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType("text/html;charset=UTF-8")
                .expectBody().returnResult().getResponseBody();

        assertNotNull(body, "Response body is null");
        String page = new String(body);
        assertTrue(page.contains("Welcome to the To-Do List Application"),
                "Expected welcome message not found!");
        assertTrue(page.contains("create-task"), "Link to create a task is missing");
        assertTrue(page.contains("tasks-list"), "Link to the task list is missing");
    }

    @Test
    @DisplayName("GET /home should display the home page")
    void testHomePath() {
        byte[] body = client().method(HttpMethod.GET)
                .uri("/home")
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType("text/html;charset=UTF-8")
                .expectBody().returnResult().getResponseBody();

        assertNotNull(body, "Response body is null");
        String page = new String(body);
        assertTrue(page.contains("Welcome to the To-Do List Application"),
                "Expected welcome message not found!");
    }

    private WebTestClient client() {
        return WebTestClient.bindToServer()
                .baseUrl("http://localhost:" + WEB_PORT)
                .build();
    }
}
