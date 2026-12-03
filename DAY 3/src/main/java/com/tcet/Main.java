package com.tcet;

import java.io.File;
import org.apache.catalina.Context;
import org.apache.catalina.WebResourceRoot;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.StandardRoot;

/**
 * Embedded Apache Tomcat 10.1 launcher for the JSPInternship web application.
 */
public class Main {

    public static void main(String[] args) throws Exception {
        int port = 9090;
        if (args.length > 0) {
            port = Integer.parseInt(args[0]);
        }
        String contextPath = "/JSPInternship";

        String webappDir = new File("src/main/webapp").getAbsolutePath();
        File classesDir = new File("target/classes");
        File baseDir = new File("target/tomcat");
        if (!baseDir.exists()) {
            baseDir.mkdirs();
        }

        Tomcat tomcat = new Tomcat();
        tomcat.setBaseDir(baseDir.getAbsolutePath());
        tomcat.setPort(port);
        tomcat.getConnector();

        Context ctx = tomcat.addWebapp(contextPath, webappDir);

        // Mount target/classes to /WEB-INF/classes so Servlets, Models, and Custom Tags load
        WebResourceRoot resources = new StandardRoot(ctx);
        if (classesDir.exists()) {
            resources.addPreResources(
                new DirResourceSet(resources, "/WEB-INF/classes", classesDir.getAbsolutePath(), "/")
            );
        }
        ctx.setResources(resources);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                tomcat.stop();
                tomcat.destroy();
            } catch (Exception ignored) {
                // Ignore errors during shutdown
            }
        }));

        tomcat.start();

        String baseUrl = "http://localhost:" + port + contextPath;
        System.out.println("======================================================================");
        System.out.println("JSPInternship Embedded Tomcat started! Direct Exercise URLs:");
        System.out.println("  Ex 1 (Student Info)    : " + baseUrl + "/ex1_studentInfo.jsp");
        System.out.println("  Ex 2 (Square & Cube)   : " + baseUrl + "/ex2_math.jsp");
        System.out.println("  Ex 3 (JSP Life Cycle)  : " + baseUrl + "/ex3_lifecycle.jsp");
        System.out.println("  Ex 4 (Session Scope)   : " + baseUrl + "/ex4_session.jsp");
        System.out.println("  Ex 5 (Login & EL)      : " + baseUrl + "/ex5_login.jsp");
        System.out.println("  Ex 6 (JSTL Condition)  : " + baseUrl + "/ex6_jstlResult.jsp");
        System.out.println("  Ex 7 (JSTL ForEach)    : " + baseUrl + "/ex7_studentList.jsp");
        System.out.println("  Ex 8 (Custom Tags)     : " + baseUrl + "/ex8_customTag.jsp");
        System.out.println("  Ex 9 (Registration)    : " + baseUrl + "/ex9_register.jsp");
        System.out.println("  Ex 10 (MVC Marks)      : " + baseUrl + "/ex10_marks.jsp");
        System.out.println("======================================================================");

        tomcat.getServer().await();
    }
}
