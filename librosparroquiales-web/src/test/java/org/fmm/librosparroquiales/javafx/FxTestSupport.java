package org.fmm.librosparroquiales.javafx;

import java.net.URL;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import org.fmm.librosparroquiales.common.service.BaptismRequestService;
import org.fmm.librosparroquiales.common.service.PersonService;
import org.fmm.librosparroquiales.javafx.controller.AbstractFxController;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.mockito.Mockito;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.data.domain.Page;

import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

/** Shared JavaFX startup, Spring-service stubs and reflection helpers for UI tests. */
public abstract class FxTestSupport {
    protected static ConfigurableApplicationContext springContext;
    protected static BaptismRequestService baptismService;
    protected static PersonService personService;

    @BeforeAll
    static void startJavaFx() throws Exception {
        CountDownLatch started = new CountDownLatch(1);
        try {
            Platform.startup(started::countDown);
        } catch (IllegalStateException alreadyStarted) {
            started.countDown();
        }
        if (!started.await(10, TimeUnit.SECONDS)) throw new IllegalStateException("JavaFX toolkit did not start");
        Platform.setImplicitExit(false);
        springContext = Mockito.mock(ConfigurableApplicationContext.class);
        baptismService = Mockito.mock(BaptismRequestService.class);
        personService = Mockito.mock(PersonService.class);
        Page<?> emptyPage = Mockito.mock(Page.class);
        Mockito.when(emptyPage.getContent()).thenReturn(java.util.List.of());
        Mockito.when(baptismService.getBaptismRequest(Mockito.any(), Mockito.isNull(), Mockito.isNull())).thenReturn((Page) emptyPage);
        Mockito.when(springContext.getBean("BaptismRequestService")).thenReturn(baptismService);
        Mockito.when(springContext.getBean("PersonService")).thenReturn(personService);
        AbstractFxController.setSpringContext(springContext);
    }

    @AfterAll
    static void stopJavaFx() {
        AbstractFxController.setSpringContext(null);
        Platform.exit();
    }

    protected static <T> T onFxThread(Callable<T> action) {
        if (Platform.isFxApplicationThread()) {
            try { return action.call(); } catch (Exception e) { throw new RuntimeException(e); }
        }
        FutureTask<T> task = new FutureTask<>(action);
        Platform.runLater(task);
        try { return task.get(15, TimeUnit.SECONDS); }
        catch (Exception e) { throw new RuntimeException("JavaFX task failed", e); }
    }

    protected static <T> T load(String resource, Class<T> controllerType) {
        return onFxThread(() -> {
            URL url = FxTestSupport.class.getResource(resource);
            if (url == null) throw new IllegalArgumentException("Missing FXML: " + resource);
            FXMLLoader loader = new FXMLLoader(url);
            loader.load();
            return controllerType.cast(loader.getController());
        });
    }

    protected static Parent loadRoot(String resource) throws Exception {
        URL url = FxTestSupport.class.getResource(resource);
        if (url == null) throw new IllegalArgumentException("Missing FXML: " + resource);
        return new FXMLLoader(url).load();
    }

    protected static Object field(Object target, String name) {
        try { var f = target.getClass().getDeclaredField(name); f.setAccessible(true); return f.get(target); }
        catch (ReflectiveOperationException e) { throw new AssertionError(e); }
    }

    protected static void setField(Object target, String name, Object value) {
        try { var f = target.getClass().getDeclaredField(name); f.setAccessible(true); f.set(target, value); }
        catch (ReflectiveOperationException e) { throw new AssertionError(e); }
    }

    protected static Object invoke(Object target, String name, Class<?>[] types, Object... args) {
        try { var m = target.getClass().getDeclaredMethod(name, types); m.setAccessible(true); return m.invoke(target, args); }
        catch (ReflectiveOperationException e) { throw new AssertionError(e); }
    }
}
