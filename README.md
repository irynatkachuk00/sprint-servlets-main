# To-Do List Web Application

## Project Overview
Create a simple Web Application for managing a To-Do List using Servlet API, JSP, HTML, and CSS.

## How to run

Java 21 and Maven are required.

```
mvn test
mvn -DskipTests package cargo:run
```

`mvn test` runs the unit and integration tests. The edit and delete tests stay red until those servlets and `edit-task.jsp` are implemented.

`mvn -DskipTests package cargo:run` builds `target/ROOT.war` and starts embedded Tomcat 10 on port 8080 at the root context, without waiting for the unfinished tests. Open [http://localhost:8080/home](http://localhost:8080/home).

Deploy `target/ROOT.war` to an external Tomcat 10 as the root application so the routes below stay the same.

## Functional Requirements
The Web Application must provide the following functionality:

1. Create a new Task with a specified Priority
2. View information about a Task in the To-Do List
3. Edit a Task in the To-Do List
4. Delete a Task from the To-Do List
5. Display all Tasks in the To-Do List

All operations must be accessible through a Web Interface.

## Application Routes and Pages

The application is served at the root context. Every route below is `http://<host>:<port><route>`.

### 1. Home Page
**Route:** `/` and `/home`

A landing page with navigation links to create a task and to show all tasks. The page contains the text `Welcome to the To-Do List Application`.

The header on every page links to `home`, `create-task`, and `tasks-list` relative to the application context.

### 2. Create Task Page
**Route:** `/create-task`

`GET` shows a form with fields `title` and `priority`. `POST` creates a task.

**Notes:**
- Priority is the enum `com.softserve.itacademy.model.Priority` with the exact values `LOW`, `MEDIUM`, and `HIGH`. The form must submit those names.
- A successful create responds with **302** and `Location: /tasks-list`.
- If a task with the same title already exists, the response stays on this page with **200** and the exact text `Task with a given name already exists!`.

### 3. Tasks List Page
**Route:** `/tasks-list`

`GET` shows every task from the repository in a table. Each row links to:

- `read-task?id=<task id>`
- `edit-task?id=<task id>`
- `delete-task?id=<task id>`

### 4. Read Task Page
**Route:** `/read-task?id=<task ID>`

`GET` shows the task title and priority for that id. The title is the stored title, with nothing added in front of it.

**Error handling:**
- If the id is not in the list, respond with **404**, forward to `error.jsp`, and show the exact text `Task with ID '<id>' not found!`.

### 5. Edit Task Page
**Route:** `/edit-task?id=<task ID>`

`GET` shows a form filled with the current title and priority, including a hidden field `name="id"` with the task id. The page title is `Edit existing Task`.

`POST` reads `id`, `title`, and `priority`.

- On success, update that same task and respond with **302** and `Location: /tasks-list`.
- If another task already has the submitted title, stay on the edit page with **200** and the exact text `Task with a given name already exists!`.
- If the id is not in the list, respond with **404** and the exact text `Task with ID '<id>' not found!`.

Change the task object returned by the repository. `new Task(title, priority)` always receives a new id, so passing that new object to `update` does not replace the existing task.

### 6. Delete Task
**Route:** `/delete-task?id=<task ID>`

`GET` deletes that task and responds with **302** and `Location: /tasks-list`. There is no confirmation page. JavaScript is not allowed.

If the id is not in the list, respond with **404** and the exact text `Task with ID '<id>' not found!`.

## Technical Requirements

- JavaScript and JavaScript libraries like jQuery are not allowed
- All pages must contain valid HTML and CSS code
- Use only standard Servlet API and JSP tags (Expression Language or Scriptlets)
- Do not use JSTL
- JSP pages should be located in `WEB-INF/pages/` to prevent direct access
- All styles should be in `WEB-INF/styles/main.css` and included in JSPs
- Error handling must be implemented via `error.jsp` and the HTTP status codes named above
- Build redirects with `request.getContextPath()`, so the `Location` header is `/tasks-list` when the application is deployed at the root context

## Remaining Tasks

Home, create, the task list, and read are already implemented. Finish the pieces below.

### 1. Task Editing Logic (`UpdateTaskServlet`)
*   **GET:** Read `id`, find the task, and forward it to `edit-task.jsp`. If it is missing, respond **404** with `Task with ID '<id>' not found!`.
*   **POST:** Read `id`, `title`, and `priority`. Update the existing task. On success, redirect to `/tasks-list`. On a duplicate title, forward back to the edit page with **200** and `Task with a given name already exists!`.

### 2. Edit Page View (`edit-task.jsp`)
*   Create a form like the create form, pre-filled with the current title and priority.
*   Add a hidden field named `id`.
*   Show the request attribute `error` when it is present, the same way `create-task.jsp` does.

### 3. Task Deletion (`DeleteTaskServlet`)
*   **GET:** Delete the task with the given `id` and redirect to `/tasks-list`.
*   If the id is missing from the list, respond **404** with `Task with ID '<id>' not found!`.

## Submission Requirements

Record a short video (5-10 minutes) demonstrating the functionality of your Web Application and publish it on your YouTube channel.

## Useful Links

### Java & Jakarta EE
- [Jakarta Servlet Specification](https://jakarta.ee/specifications/servlet/) - Official documentation for Jakarta Servlet API
- [Java EE Tutorial](https://docs.oracle.com/javaee/7/tutorial/servlets.htm) - Oracle's tutorial on Servlet technology
- [Jakarta EE Tutorial](https://eclipse-ee4j.github.io/jakartaee-tutorial/) - Comprehensive guide to Jakarta EE

### JSP (JavaServer Pages)
- [JSP Documentation](https://docs.oracle.com/javaee/5/tutorial/doc/bnagx.html) - Oracle's guide to JavaServer Pages

### Web Development
- [HTML MDN Web Docs](https://developer.mozilla.org/en-US/docs/Web/HTML) - Comprehensive HTML resources and tutorials
- [CSS MDN Web Docs](https://developer.mozilla.org/en-US/docs/Web/CSS) - Complete CSS reference and guides
- [W3Schools HTML Tutorial](https://www.w3schools.com/html/) - Interactive HTML learning resource
- [W3Schools CSS Tutorial](https://www.w3schools.com/css/) - Step-by-step CSS tutorials

### Application Servers
- [Apache Tomcat](https://tomcat.apache.org/) - Servlet container used in the application
- [Tomcat 10.1 Documentation](https://tomcat.apache.org/tomcat-10.1-doc/index.html) - Official Apache Tomcat documentation

### Design Patterns
- [MVC Pattern](https://www.tutorialspoint.com/design_pattern/mvc_pattern.htm) - Model-View-Controller architecture explanation
- [Java Design Patterns](https://www.javatpoint.com/design-patterns-in-java) - Common design patterns used in Java applications
