package com.college;

import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.StandardRoot;

import java.io.File;

public class TomcatLauncher {
    public static void main(String[] args) throws Exception {
        int port = 8085;
        Tomcat tomcat = new Tomcat();
        tomcat.setPort(port);
        tomcat.getConnector();

        String webappDirLocation = new File("WebContent").getAbsolutePath();
        Context ctx = tomcat.addWebapp("/CourseRegistrationSystem", webappDirLocation);

        File additionWebInfClasses = new File("WebContent/WEB-INF/classes");
        StandardRoot resources = new StandardRoot(ctx);
        resources.addPreResources(new DirResourceSet(
                resources, "/WEB-INF/classes", additionWebInfClasses.getAbsolutePath(), "/"));
        ctx.setResources(resources);

        tomcat.start();
        System.out.println("Server started! Open in browser:");
        System.out.println("http://localhost:" + port + "/CourseRegistrationSystem/");
        tomcat.getServer().await();
    }
}
