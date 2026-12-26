package org.fmm.librosparroquiales.javafx;

import org.fmm.librosparroquiales.common.config.LibrosParroquialesConfig;
import org.fmm.librosparroquiales.ui.LibrosparroquialesFxApp;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

import javafx.application.Application;

public class LauncherLibrosparroquialesFxApp {
	private static Logger logger = LoggerFactory.getLogger(Launcher.class);
	public static void main(String[] args) {
//		checkFile(args);
        Application.launch(LibrosparroquialesFxApp.class, args);
    }
	
	private static void checkFile(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(LibrosParroquialesConfig.class, args);
        String appName = context.getEnvironment().getProperty("spring.application.name");
        String datasourceUrl = context.getEnvironment().getProperty("spring.datasource.url");
        logger.debug(appName);
        logger.debug(datasourceUrl);

//        System.out.println(appName);
//        System.out.println(datasourceUrl);
		
	}
	
}
