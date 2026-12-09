package org.fmm.librosparroquiales.db.h2.bootstrap;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.context.EnvironmentAware;
import org.springframework.context.annotation.Profile;
import org.springframework.core.Ordered;
import org.springframework.core.PriorityOrdered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.Environment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.stereotype.Component;

import javafx.application.Platform;
import javafx.stage.Stage;

@Component
@Profile("h2")
public class H2BootstrapInitializer implements BeanFactoryPostProcessor, EnvironmentAware, PriorityOrdered {

    private ConfigurableEnvironment environment;

    @Autowired
    private Stage primaryStage;
    
    @Override
    public void setEnvironment(Environment environment) {
        if (environment instanceof ConfigurableEnvironment configurableEnv) {
            this.environment = configurableEnv;
        }
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }

    @Override
    public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) throws BeansException {
        if (environment == null) {
            return;
        }

        Optional<Map<String, Object>> dbPropsOpt = callPrepareDatasourcePropertiesOnFxThread();
        if (dbPropsOpt.isEmpty()) {
            throw new H2BootstrapCancelledException("Operación cancelada por el usuario al solicitar la contraseña maestra.");
        }

        Map<String, Object> dbProps = dbPropsOpt.get();
        environment.getPropertySources().addFirst(
                new MapPropertySource("h2DynamicDatasourceProperties", dbProps)
        );
    }

    private Optional<Map<String, Object>> callPrepareDatasourcePropertiesOnFxThread() {
        if (Platform.isFxApplicationThread()) {
            return H2PrepareProperties.prepareDatasourceProperties(primaryStage);
        }

        CompletableFuture<Optional<Map<String, Object>>> future = new CompletableFuture<>();
        Platform.runLater(() -> {
            try {
                future.complete(H2PrepareProperties.prepareDatasourceProperties(primaryStage));
            } catch (Throwable ex) {
                future.completeExceptionally(ex);
            }
        });
        return future.join();
    }

    public static class H2BootstrapCancelledException extends RuntimeException {
        private static final long serialVersionUID = 279494754645569290L;

		public H2BootstrapCancelledException(String message) {
            super(message);
        }
    }

}
