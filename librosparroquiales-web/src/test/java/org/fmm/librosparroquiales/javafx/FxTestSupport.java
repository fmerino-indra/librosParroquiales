package org.fmm.librosparroquiales.javafx;

import java.lang.reflect.Constructor;
import java.net.URL;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import org.fmm.librosparroquiales.common.service.BaptismRequestService;
import org.fmm.librosparroquiales.common.service.PersonService;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.mockito.Mockito;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.data.domain.Page;

import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

public abstract class FxTestSupport {
    protected static ConfigurableApplicationContext springContext;
    protected static BaptismRequestService baptismService;
    protected static PersonService personService;

    private static final Map<Class<?>, Object> TEST_BEANS = new HashMap<>();

    @SuppressWarnings({ "unchecked", "rawtypes"})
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

        TEST_BEANS.clear();
        
        springContext = Mockito.mock(ConfigurableApplicationContext.class, invocation -> {
            if ("getBean".equals(invocation.getMethod().getName())
                    && invocation.getArguments().length == 1
                    && invocation.getArguments()[0] instanceof Class<?> type) {
                return resolveOrCreate(type);
            }
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        });        
        registerBean(ConfigurableApplicationContext.class, springContext);
        registerBean(ApplicationContext.class, springContext);

        registerBean(SpringFxmlLoader.class, new SpringFxmlLoader(springContext));    	
        
        
        baptismService = registerMock(BaptismRequestService.class);
        personService = registerMock(PersonService.class);

        Page<?> emptyPage = Mockito.mock(Page.class);
        Mockito.when(emptyPage.getContent()).thenReturn(java.util.List.of());
        Mockito.when(baptismService.getBaptismRequest(Mockito.any(), Mockito.isNull(), Mockito.isNull()))
                .thenReturn((Page) emptyPage);

//        Mockito.when(springContext.getBean("BaptismRequestService")).thenReturn(baptismService);
//        Mockito.when(springContext.getBean("PersonService")).thenReturn(personService);
        
/* Error conocido de Eclipse, de hecho en maven funciona bien    	
        Mockito.when(springContext.getBean(Mockito.<Class<?>>any())).thenAnswer(invocation -> resolveOrCreate(invocation.getArgument(0)));
*/      

/*        FallaN por el problema de genéricos del compilador de Eclipse:
 * 
        Mockito.when(
        	springContext.getBean(Mockito.<Class<?>>any())
        	)
        	.thenAnswer(invocation -> resolveOrCreate(invocation.getArgument(0))
        );
*/        
/*      Esta versión, además, falla en Maven        
        Mockito.when(
            	springContext.getBean(Mockito.any(Class.class))
            	)
            	.thenAnswer(invocation -> resolveOrCreate(invocation.getArgument(0))
            );
*/
/*
        Mockito.when(
            	springContext.getBean(Mockito.argThat((Class<?> c) -> true))
            	)
            	.thenAnswer(invocation -> resolveOrCreate(invocation.getArgument(0))
            );
*/
        
/*
 Esta también falla en maven y en eclipse         
        Class<?> anyClass = Mockito.argThat(c -> true);
        Mockito.doAnswer(
        	invocation -> resolveOrCreate(invocation.getArgument(0))
        ).when(springContext)
        .getBean(anyClass);
 */
 /* Como no hay forma de que funciona el tema de los matchers, vamos a intentar cambiar la obtención del Spring Context
springContext = Mockito.mock(ConfigurableApplicationContext.class, invocation -> {
    if ("getBean".equals(invocation.getMethod().getName())
            && invocation.getArguments().length == 1
            && invocation.getArguments()[0] instanceof Class<?> type) {
        return resolveOrCreate(type);
    }
    return Mockito.RETURNS_DEFAULTS.answer(invocation);
});

en lugar de:
        springContext = Mockito.mock(ConfigurableApplicationContext.class);

 
 */

    }
    @AfterAll
    protected static void stopJavaFx() {
        TEST_BEANS.clear();
    }

    @SuppressWarnings({ "unused" })
    private void setUpRealNavigation() {
        // Configura springContext.getBean(Class) para que use la misma factoría que FxTestSupport

    	Mockito.when(
    			springContext.getBean(Mockito.<Class<?>>any())
    		)
        	.thenAnswer(invocation -> resolveOrCreate(invocation.getArgument(0)));
/*
        Mockito.doAnswer(
        		invocation -> resolveOrCreate(invocation.getArgument(0))
        )
        .when(springContext).getBean(Mockito.any(Class.class));
*/

        // Registra un SpringFxmlLoader real si tus controladores lo reciben por constructor
        registerBean(SpringFxmlLoader.class, new SpringFxmlLoader(springContext));    	
    }
    /**
     * Registra un mock nuevo para el tipo indicado y lo asocia al contexto simulado.
     */
    protected static <T> T registerMock(Class<T> beanClass) {
        return registerBean(beanClass, Mockito.mock(beanClass));
    }

    /**
     * Registra cualquier instancia (real o mock) para que se inyecte en los constructores
     * de los controladores o se devuelva cuando se pida a springContext.getBean(beanClass).
     */
    protected static <T> T registerBean(Class<T> beanClass, T instance) {
        TEST_BEANS.put(beanClass, instance);
        Mockito.when(springContext.getBean(beanClass)).thenReturn(instance);
        return instance;
    }

    protected static <T> T onFxThread(Callable<T> action) {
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

    protected static <T> T load(String resource, Class<T> controllerType) {
        return onFxThread(() -> {
            FXMLLoader loader = createConfiguredLoader(resource);
            loader.load();
            return controllerType.cast(loader.getController());
        });
    }

    protected static Parent loadRoot(String resource) {
        return onFxThread(() -> {
            FXMLLoader loader = createConfiguredLoader(resource);
            return loader.load();
        });
    }

    private static FXMLLoader createConfiguredLoader(String resource) {
        URL url = FxTestSupport.class.getResource(resource);
        if (url == null)
            throw new IllegalArgumentException("Missing FXML: " + resource);
        FXMLLoader loader = new FXMLLoader(url);
        loader.setControllerFactory(FxTestSupport::resolveOrCreate);
        return loader;
    }

    private static Object resolveOrCreate(Class<?> type) {
    	if (type == null)
    		return null;
        Object existing = TEST_BEANS.get(type);
        if (existing != null) {
            return existing;
        }
        // Si algún bean registrado implementa la interfaz o hereda del tipo pedido
        for (Map.Entry<Class<?>, Object> entry : TEST_BEANS.entrySet()) {
            if (type.isAssignableFrom(entry.getKey())) {
                return entry.getValue();
            }
        }
        // Si es otro controlador del proyecto, lo instanciamos de verdad
        if (type.getName().contains(".controller.")) {
            return instantiateController(type);
        }
        // Cualquier otro servicio/componente se crea como mock automáticamente
        return registerMock(type);
    }

    private static Object instantiateController(Class<?> type) {
        try {
            var ctor = Arrays.stream(type.getDeclaredConstructors())
                    .max(Comparator.comparingInt(Constructor::getParameterCount))
                    .orElseThrow();
            ctor.setAccessible(true);
            Object[] args = Arrays.stream(ctor.getParameterTypes())
                    .map(FxTestSupport::resolveOrCreate)
                    .toArray();
            return ctor.newInstance(args);
        } catch (Exception e) {
            throw new IllegalStateException("Cannot instantiate controller " + type.getName(), e);
        }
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

    protected static void setField(Object target, String name, Object value) {
        try {
            var f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            f.set(target, value);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }

    protected static Object invoke(Object target, String name, Class<?>[] types, Object... args) {
        try {
            var m = target.getClass().getDeclaredMethod(name, types);
            m.setAccessible(true);
            return m.invoke(target, args);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }
}
