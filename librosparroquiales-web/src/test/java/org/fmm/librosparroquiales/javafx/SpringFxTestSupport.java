package org.fmm.librosparroquiales.javafx;

import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import org.fmm.librosparroquiales.common.config.LibrosParroquialesConfigTest;
import org.fmm.librosparroquiales.common.service.BaptismRequestService;
import org.fmm.librosparroquiales.common.service.PersonService;
import org.fmm.librosparroquiales.common.service.RelativeService;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

@SpringBootTest(
	    classes = LibrosParroquialesConfigTest.class,
	    webEnvironment = SpringBootTest.WebEnvironment.NONE,
	    properties = {
	            "spring.autoconfigure.exclude=" +
	                "org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration," +
	                "org.springframework.boot.autoconfigure.jdbc.DataSourceTransactionManagerAutoConfiguration," +
	                "org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration," +
	                "org.springframework.boot.autoconfigure.h2.H2ConsoleAutoConfiguration"
	        }
	    
)
public abstract class SpringFxTestSupport {
    @Autowired
    protected SpringFxmlLoader springFxmlLoader;

    // Mockeamos los servicios para controlar exactamente qué devuelven en cada test
    // (Si usas Spring Boot < 3.4, cambia @MockitoBean por @MockBean)
    @MockitoBean
    protected BaptismRequestService baptismService;

    @MockitoBean
    protected PersonService personService;
	
    @MockitoBean
    protected RelativeService relativeService;
	
    protected Logger logger = LoggerFactory.getLogger(this.getClass());

//    protected static ConfigurableApplicationContext springContext;
  
	@BeforeAll
    protected static void startJavaFx() throws Exception {
        Platform.setImplicitExit(false);
        CountDownLatch started = new CountDownLatch(1);
        try {
            Platform.startup(started::countDown);
        } catch (IllegalStateException alreadyStarted) {
            started.countDown();
        }
        if (!started.await(10, TimeUnit.SECONDS))
            throw new IllegalStateException("JavaFX toolkit did not start");
    }
    @AfterAll
    protected static void stopJavaFx() {
//        TEST_BEANS.clear();
    }
    
    protected static Object field(Object target, String name) {
        try {
            var f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return f.get(target);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }

    
    
    public static <T> T onFxThread(Callable<T> action) {
        if (Platform.isFxApplicationThread()) {
            try {
                return action.call();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        FutureTask<T> task = new FutureTask<>(action);
        Platform.runLater(task);
        try {
            return task.get(1500, TimeUnit.SECONDS);
        } catch (Exception e) {
            throw new RuntimeException("JavaFX task failed", e);
        }
    }

    protected <T> T loadView(String resource, Class<T> controllerType) {
        return onFxThread(() -> {
            FXMLLoader loader = springFxmlLoader.getLoader(resource);
            loader.load();
            return controllerType.cast(loader.getController());
        });
    }

    protected Parent loadRoot(String resource) {
        return onFxThread(() -> {
            FXMLLoader loader = springFxmlLoader.getLoader(resource);
            return loader.load();
        });
    }
}
