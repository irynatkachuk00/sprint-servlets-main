package com.softserve.itacademy.controller.integration;

import com.softserve.itacademy.model.Task;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.reactive.server.WebTestClient;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReadTaskServletIT extends BaseIT {

    @Test
    @DisplayName("GET /read-task with a stored id shows that task")
    void testValidGetRequest() {
        Task task = testTasks.get(0);

        byte[] body = client().method(HttpMethod.GET)
                .uri("/read-task?id=" + task.getId())
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType("text/html;charset=UTF-8")
                .expectBody().returnResult().getResponseBody();

        assertNotNull(body, "Response body is null");
        String page = new String(body);
        assertTrue(page.contains(task.getTitle()), "Expected task title not found!");
        assertTrue(page.contains(task.getPriority().name()), "Expected task priority not found!");
    }

    @Test
    @DisplayName("GET /read-task with an unknown id returns 404")
    void testInvalidGetRequest() {
        int missingId = 1_000_000;

        byte[] body = client().method(HttpMethod.GET)
                .uri("/read-task?id=" + missingId)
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
