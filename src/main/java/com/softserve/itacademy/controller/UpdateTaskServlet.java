package com.softserve.itacademy.controller;

import com.softserve.itacademy.model.Priority;
import com.softserve.itacademy.model.Task;
import com.softserve.itacademy.repository.TaskRepository;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

// URL path for accessing this servlet
@WebServlet("/edit-task")
public class UpdateTaskServlet extends HttpServlet {

    private TaskRepository taskRepository;

    @Override
    public void init() {
        taskRepository = TaskRepository.getTaskRepository();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        String idStr = request.getParameter("id");
        if (idStr != null && !idStr.isEmpty()) {
            try {
                int id = Integer.parseInt(idStr);
                Task task = taskRepository.read(id);
                if (task != null) {
                    request.setAttribute("task", task);
                    request.getRequestDispatcher("/WEB-INF/pages/edit-task.jsp").forward(request, response);
                } else {
                    response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    request.setAttribute("message", "Task with ID '" + id + "' not found!");
                    request.getRequestDispatcher("/WEB-INF/pages/error.jsp").forward(request, response);
                }
            } catch (NumberFormatException e) {
                request.setAttribute("message", "Invalid Task ID format!");
                request.getRequestDispatcher("/WEB-INF/pages/error.jsp").forward(request, response);
            }
        } else {
            request.setAttribute("message", "Task ID is missing!");
            request.getRequestDispatcher("/WEB-INF/pages/error.jsp").forward(request, response);
        }
    }


    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        request.setCharacterEncoding("UTF-8");
        String title = request.getParameter("title");
        String priorityStr = request.getParameter("priority");

        String idStr = request.getParameter("id");
        int id;
        if (idStr != null && !idStr.isEmpty()) {
            try {
                id = Integer.parseInt(idStr);
            } catch (NumberFormatException e) {
                showError(request, response, HttpServletResponse.SC_BAD_REQUEST, "Invalid Task ID format!");
                return;
            }
        } else {
            showError(request, response, HttpServletResponse.SC_BAD_REQUEST, "Task ID is missing!");
            return;
        }

        Task task = taskRepository.read(id);
        if (task == null) {
            showError(request, response, HttpServletResponse.SC_NOT_FOUND, "Task with ID '" + id + "' not found!");
            return;
        }

        if (title == null || title.isBlank() || priorityStr == null || priorityStr.isBlank()) {
            showError(request, response, HttpServletResponse.SC_BAD_REQUEST, "Title and priority are required!");
            return;
        }

        Priority priority;
        try {
            priority = Priority.valueOf(priorityStr);
        } catch (IllegalArgumentException e) {
            showError(request, response, HttpServletResponse.SC_BAD_REQUEST, "Invalid priority!");
            return;
        }

        // read() returns the stored object, so check the title before changing it.
        boolean titleExists = taskRepository.all().stream()
                .anyMatch(t -> t.getId() != id && t.getTitle().equals(title));
        if (titleExists) {
            request.setAttribute("error", "Task with a given name already exists!");
            request.setAttribute("task", task);
            request.getRequestDispatcher("/WEB-INF/pages/edit-task.jsp").forward(request, response);
            return;
        }

        String previousTitle = task.getTitle();
        Priority previousPriority = task.getPriority();
        task.setTitle(title);
        task.setPriority(priority);
        if (!taskRepository.update(task)) {
            task.setTitle(previousTitle);
            task.setPriority(previousPriority);
            showError(request, response, HttpServletResponse.SC_CONFLICT, "Could not update task!");
            return;
        }

        response.sendRedirect(request.getContextPath() + "/tasks-list");
    }

    private void showError(HttpServletRequest request, HttpServletResponse response, int status, String message)
            throws ServletException, IOException {
        response.setStatus(status);
        request.setAttribute("message", message);
        request.getRequestDispatcher("/WEB-INF/pages/error.jsp").forward(request, response);
    }
}
