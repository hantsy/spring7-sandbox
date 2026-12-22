package com.example.demo;

import com.example.demo.web.WebConfig;
import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.DispatcherServlet;

public class Application {
    public static final Logger log = LoggerFactory.getLogger(Application.class);

    public static void main(String[] args) throws Exception {
        var context = new AnnotationConfigWebApplicationContext();
        context.register(AppConfig.class, WebConfig.class, JacksonJsonMapperConfig.class);

        Tomcat tomcat = new Tomcat();
        tomcat.setPort(8080);
        tomcat.getConnector();

        Context tomcatContext = tomcat.addContext("", null);
        DispatcherServlet servlet = new DispatcherServlet(context);
        var registration = Tomcat.addServlet(tomcatContext, "dispatcher", servlet);
        registration.setLoadOnStartup(1);
        registration.addMapping("/");

        tomcat.start();
        log.info("Hibernate Validator example started at http://localhost:8080/customers");
        tomcat.getServer().await();
    }
}
