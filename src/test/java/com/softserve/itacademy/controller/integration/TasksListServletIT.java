package com.softserve.itacademy.controller.integration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.reactive.server.WebTestClient;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TasksListServletIT extends BaseIT {

    @Test
    @DisplayName("GET /tasks-list shows every stored task")
    void testValidGetRequest() {
        byte[] body = client().method(HttpMethod.GET)
                .uri("/tasks-list")
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType("text/html;charset=UTF-8")
                .expectBody().returnResult().getResponseBody();

        assertNotNull(body, "Response body is null");
        String page = new String(body);
        assertTrue(page.contains(testTasks.get(0).getTitle()), "First task is missing from the list");
        assertTrue(page.contains(testTasks.get(1).getTitle()), "Second task is missing from the list");
        assertTrue(page.contains("read-task?id=" + testTasks.get(0).getId()), "Read link is missing");
        assertTrue(page.contains("edit-task?id=" + testTasks.get(0).getId()), "Edit link is missing");
        assertTrue(page.contains("delete-task?id=" + testTasks.get(0).getId()), "Delete link is missing");
    }

    private WebTestClient client() {
        return WebTestClient.bindToServer()
                .baseUrl("http://localhost:" + WEB_PORT)
                .build();
    }
}
