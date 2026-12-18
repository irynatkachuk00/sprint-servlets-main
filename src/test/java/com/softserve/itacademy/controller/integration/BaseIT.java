package com.softserve.itacademy.controller.integration;

import com.softserve.itacademy.model.Priority;
import com.softserve.itacademy.model.Task;
import com.softserve.itacademy.repository.TaskRepository;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.WebResourceRoot;
import org.apache.catalina.core.StandardContext;
import org.apache.catalina.loader.WebappLoader;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.StandardRoot;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Base class for integration tests.
 * Starts one embedded Tomcat that loads application classes from the test class loader,
 * so the repository seeded here is the repository the servlets use.
 */
public abstract class BaseIT {

    protected static Tomcat tomcat;
    protected static final String WEB_PORT = "8081";
    protected List<Task> testTasks;

    @BeforeAll
    public static void startServer() throws LifecycleException {
        String webappDirLocation = "src/main/webapp/";
        tomcat = new Tomcat();
        tomcat.setBaseDir(new File("target/tomcat").getAbsolutePath());
        tomcat.setPort(Integer.parseInt(WEB_PORT));
        tomcat.getConnector();

        StandardContext ctx = (StandardContext) tomcat.addWebapp("", new File(webappDirLocation).getAbsolutePath());
        WebappLoader loader = new WebappLoader();
        loader.setDelegate(true);
        ctx.setLoader(loader);
        ctx.setParentClassLoader(BaseIT.class.getClassLoader());

        File classes = new File("target/classes");
        WebResourceRoot resources = new StandardRoot(ctx);
        resources.addPreResources(new DirResourceSet(resources, "/WEB-INF/classes",
                classes.getAbsolutePath(), "/"));
        ctx.setResources(resources);

        tomcat.start();
    }

    @AfterAll
    public static void stopServer() throws LifecycleException {
        if (tomcat != null) {
            tomcat.stop();
            tomcat.destroy();
        }
    }

    @BeforeEach
    public void setUp() {
        TaskRepository repository = TaskRepository.getTaskRepository();
        repository.deleteAll();

        testTasks = new ArrayList<>();
        Task task1 = new Task("Test Task 1", Priority.HIGH);
        Task task2 = new Task("Test Task 2", Priority.MEDIUM);
        repository.create(task1);
        repository.create(task2);
        testTasks.add(task1);
        testTasks.add(task2);
    }

    @AfterEach
    public void tearDown() {
        TaskRepository.getTaskRepository().deleteAll();
    }
}
