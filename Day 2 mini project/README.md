# BookStore Servlet Web Application

A Java Servlet & Maven WAR web application implementing login/logout, a shared book catalogue, session-backed shopping cart, order checkout, request logging, authentication filtering, lifecycle listeners, cookies, and URL rewriting.

## Run Immediately with `Main.java` (No Maven or Tomcat Required)

From inside the `BookStore` directory:

```powershell
mkdir build -Force | Out-Null
$sources = @(Get-ChildItem -Path runner-shim, src\main\java -Filter *.java -Recurse | ForEach-Object { $_.FullName }) + (Resolve-Path Main.java).Path
javac -encoding UTF-8 -d build $sources
java -cp build Main
```

Then open `http://localhost:8080/BookStore/` in your browser (pass a custom port with `java -cp build Main 9090`).

## Build & Deploy as a WAR (Tomcat 9)

1. Build the WAR package with Maven:
   ```bash
   cd BookStore
   mvn clean package
   ```
   This produces `target/BookStore.war`.

2. Deploy `target/BookStore.war` into `<TOMCAT_HOME>/webapps/` and start Tomcat.
3. Open `http://localhost:8080/BookStore/` in your browser.

> **Note for Tomcat 10 / 11:** Tomcat 10+ uses `jakarta.servlet.*` instead of `javax.servlet.*`. Update `pom.xml` to `jakarta.servlet:jakarta.servlet-api:6.0.0` and replace `javax.servlet` imports with `jakarta.servlet` if deploying on Tomcat 10+.

## Demo Credentials

- `admin` / `admin123`
- `student` / `book123`
- `alice` / `alice123`
