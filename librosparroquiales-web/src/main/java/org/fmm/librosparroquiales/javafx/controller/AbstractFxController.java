package org.fmm.librosparroquiales.javafx.controller;

import org.fmm.librosparroquiales.common.service.BaptismRequestService;
import org.fmm.librosparroquiales.common.service.PersonService;
import org.fmm.librosparroquiales.common.service.RelativeService;
import org.springframework.context.ConfigurableApplicationContext;

public class AbstractFxController {
	
	protected static ConfigurableApplicationContext springContext;
	
	public BaptismRequestService getBaptismRequestServiceBean() {
		BaptismRequestService baptismRequestService = null;
        // 2. Cargar datos simulados (Esto se sustituirá por: baptismService.findLatestRequests())
//        baptismRequestService = (BaptismRequestService)Launcher.springContext.getBean("BaptismRequestService");
        baptismRequestService = (BaptismRequestService)springContext.getBean("BaptismRequestService");
        return baptismRequestService;
	}
	public PersonService getPersonServiceBean() {
		PersonService personService = null;
        // 2. Cargar datos simulados (Esto se sustituirá por: baptismService.findLatestRequests())
//        personService = (PersonService)Launcher.springContext.getBean("PersonService");
        personService = (PersonService)springContext.getBean("PersonService");
        return personService;
	}
	public RelativeService getRelativeServiceBean() {
		RelativeService relativeService = null;
        // 2. Cargar datos simulados (Esto se sustituirá por: baptismService.findLatestRequests())
//		relativeService = (RelativeService)Launcher.springContext.getBean("RelativeService");
		relativeService = (RelativeService)springContext.getBean("RelativeService");
        return relativeService;
	}
	public static void setSpringContext(ConfigurableApplicationContext springContextLocal) {
		springContext = springContextLocal;
	}
}
