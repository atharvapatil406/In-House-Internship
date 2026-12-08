# Online Student Course Registration & Management System (Embedded Tomcat Edition)

Run the entire Servlet + JSP web application directly from VS Code using `TomcatLauncher.java`—no separate Tomcat server installation required.

## Quick Setup & Run in VS Code
1. **Create Database**: Open `schema.sql` inside your active connection tab in **MySQL Workbench** and click **Execute** (lightning bolt) to create `courseregdb`.
2. **Add 4 JARs to `WebContent/WEB-INF/lib/`**:
   - `mysql-connector-j-26.10.0.jar` (copy from your previous project)
   - `tomcat-embed-core-9.0.89.jar` (download from `repo1.maven.org/maven2/org/apache/tomcat/embed/tomcat-embed-core/9.0.89/`)
   - `tomcat-embed-jasper-9.0.89.jar` (download from `repo1.maven.org/maven2/org/apache/tomcat/embed/tomcat-embed-jasper/9.0.89/`)
   - `jstl-1.2.jar` (download from `repo1.maven.org/maven2/javax/servlet/jstl/1.2/`)
3. **Run the Web App**:
   - Open `src/com/college/TomcatLauncher.java` in VS Code and click **Run** above `main()`.
   - Open `http://localhost:8080/CourseRegistrationSystem/` in your browser.

## Demo Login Credentials
- **Student Login**: `rahul@college.edu` / `student123`
- **Admin Login**: `admin@college.edu` / `admin123`
