import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.annotation.WebInitParam;
import org.apache.catalina.Context;
import org.apache.catalina.Wrapper;
import org.apache.catalina.servlets.DefaultServlet;
import org.apache.catalina.startup.Tomcat;
import org.apache.tomcat.util.descriptor.web.ErrorPage;

import java.io.*;
import java.util.Arrays;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicInteger;

public class Main {
    private static Tomcat tomcat;
    private static boolean isRunning = false;

    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n==========================================");
            System.out.println("   EMBEDDED TOMCAT SERVLET CONTROL MENU   ");
            System.out.println("==========================================");
            System.out.println("1. Start Server (http://localhost:8081/)");
            System.out.println("2. View All Available Routes");
            System.out.println("3. Stop Server");
            System.out.println("4. Exit Application");
            System.out.print("Enter your choice (1-4): ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    startServer();
                    break;
                case "2":
                    printRoutes();
                    break;
                case "3":
                    stopServer();
                    break;
                case "4":
                    stopServer();
                    System.out.println("Exiting...");
                    scanner.close();
                    System.exit(0);
                    break;
                default:
                    System.out.println("Invalid choice. Please enter 1, 2, 3, or 4.");
            }
        }
    }

    private static void startServer() throws Exception {
        if (isRunning) {
            System.out.println("Server is already running at http://localhost:8081/");
            return;
        }

        tomcat = new Tomcat();
        tomcat.setPort(8081);
        tomcat.getConnector();

        Context ctx = tomcat.addContext("", new File(".").getAbsolutePath());

        // 1. Application-wide settings (web.xml equivalents)
        ctx.setDisplayName("MyApp");
        ctx.setSessionTimeout(30);
        ctx.addParameter("appName", "Library Portal");

        // 2. Static files & 404 Error Page
        Tomcat.addServlet(ctx, "default", new DefaultServlet());
        ctx.addServletMappingDecoded("/", "default");
        ctx.addWelcomeFile("index.html");

        ErrorPage error404 = new ErrorPage();
        error404.setErrorCode(404);
        error404.setLocation("/notfound.html");
        ctx.addErrorPage(error404);

        // 3. HelloServlet (/hello and /hi)
        Wrapper helloWrapper = Tomcat.addServlet(ctx, "hello", new HelloServlet());
        helloWrapper.addInitParameter("greeting", "Welcome");
        helloWrapper.setLoadOnStartup(1);
        ctx.addServletMappingDecoded("/hello", "hello");
        ctx.addServletMappingDecoded("/hi", "hello");

        // 4. LifeCycleServlet (/life)
        Wrapper lifeWrapper = Tomcat.addServlet(ctx, "LifeCycleServlet", new LifeCycleServlet());
        lifeWrapper.setLoadOnStartup(1);
        ctx.addServletMappingDecoded("/life", "LifeCycleServlet");

        // 5. InfoServlet (/info)
        Tomcat.addServlet(ctx, "InfoServlet", new InfoServlet());
        ctx.addServletMappingDecoded("/info", "InfoServlet");

        // 6. GreetServlet (/greet)
        Wrapper greetWrapper = Tomcat.addServlet(ctx, "GreetServlet", new GreetServlet());
        greetWrapper.addInitParameter("greeting", "Welcome");
        ctx.addServletMappingDecoded("/greet", "GreetServlet");

        // 7. LoginServlet & WelcomeServlet (/login, /welcome, /login-error)
        Tomcat.addServlet(ctx, "LoginServlet", new LoginServlet());
        ctx.addServletMappingDecoded("/login", "LoginServlet");

        Tomcat.addServlet(ctx, "WelcomeServlet", new WelcomeServlet());
        ctx.addServletMappingDecoded("/welcome", "WelcomeServlet");
        ctx.addServletMappingDecoded("/login-error", "WelcomeServlet");

        // 8. RegisterServlet (/register)
        Tomcat.addServlet(ctx, "RegisterServlet", new RegisterServlet());
        ctx.addServletMappingDecoded("/register", "RegisterServlet");

        // 9. CookieServlet (/cookie)
        Tomcat.addServlet(ctx, "CookieServlet", new CookieServlet());
        ctx.addServletMappingDecoded("/cookie", "CookieServlet");

        tomcat.start();
        isRunning = true;
        System.out.println("\n[OK] Server started! Open http://localhost:8081/ in your browser.");
    }

    private static void stopServer() throws Exception {
        if (!isRunning || tomcat == null) {
            System.out.println("Server is not currently running.");
            return;
        }
        tomcat.stop();
        tomcat.destroy();
        isRunning = false;
        System.out.println("\n[OK] Server stopped (destroy() triggered on servlets).");
    }

    private static void printRoutes() {
        System.out.println("\n--- Available Endpoints ---");
        System.out.println("Home Menu    : http://localhost:8081/");
        System.out.println("HelloServlet : http://localhost:8081/hello  (or /hi)");
        System.out.println("LifeCycle    : http://localhost:8081/life");
        System.out.println("Request Info : http://localhost:8081/info?name=Student");
        System.out.println("GreetServlet : http://localhost:8081/greet");
        System.out.println("Login Form   : http://localhost:8081/login.html");
        System.out.println("Register Form: http://localhost:8081/register.html");
        System.out.println("Cookies      : http://localhost:8081/cookie");
        System.out.println("404 Test     : http://localhost:8081/random");
    }
}

// --- Servlet 1: HelloServlet (/hello, /hi) ---
@WebServlet(
    name = "hello",
    urlPatterns = {"/hello", "/hi"},
    initParams = @WebInitParam(name = "greeting", value = "Welcome"),
    loadOnStartup = 1
)
class HelloServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String appName = getServletContext().getInitParameter("appName");
        String greeting = getServletConfig().getInitParameter("greeting");

        resp.setContentType("text/html");
        PrintWriter out = resp.getWriter();
        out.println("<h1>" + greeting + " to " + appName + "!</h1>");
        out.println("<p>Accessed via: " + req.getRequestURI() + "</p>");
        out.println("<a href='/'>Back to Menu</a>");
    }
}

// --- Servlet 2: LifeCycleServlet (/life) ---
@WebServlet(urlPatterns = "/life", loadOnStartup = 1)
class LifeCycleServlet extends HttpServlet {
    private AtomicInteger hits;

    @Override
    public void init() throws ServletException {
        hits = new AtomicInteger(0);
        System.out.println("init() called - only once");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setContentType("text/html");
        PrintWriter out = resp.getWriter();
        out.println("<p>Page hits so far: " + hits.incrementAndGet() + "</p>");
        out.println("<a href='/'>Back to Menu</a>");
    }

    @Override
    public void destroy() {
        System.out.println("destroy() called - total hits: " + hits);
    }
}

// --- Servlet 3: InfoServlet (/info) ---
@WebServlet("/info")
class InfoServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setContentType("text/html");
        PrintWriter out = resp.getWriter();
        out.println("<p>Method: " + req.getMethod() + "</p>");
        out.println("<p>URI: " + req.getRequestURI() + "</p>");
        out.println("<p>Browser: " + req.getHeader("User-Agent") + "</p>");
        out.println("<p>Client IP: " + req.getRemoteAddr() + "</p>");
        out.println("<p>name param: " + req.getParameter("name") + "</p>");
        out.println("<a href='/'>Back to Menu</a>");
    }
}

// --- Servlet 4: GreetServlet (/greet) ---
@WebServlet(
    urlPatterns = "/greet",
    initParams = @WebInitParam(name = "greeting", value = "Welcome")
)
class GreetServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String g = getServletConfig().getInitParameter("greeting");
        resp.setContentType("text/html");
        PrintWriter out = resp.getWriter();
        out.println("<p>" + g + "!</p>");
        out.println("<a href='/'>Back to Menu</a>");
    }
}

// --- Servlet 5: LoginServlet (/login) ---
@WebServlet("/login")
class LoginServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String user = req.getParameter("username");
        String pass = req.getParameter("password");

        if ("admin".equals(user) && "1234".equals(pass)) {
            req.setAttribute("name", user);
            req.getRequestDispatcher("/welcome").forward(req, resp);
        } else {
            req.setAttribute("error", "Invalid username or password");
            req.getRequestDispatcher("/login-error").forward(req, resp);
        }
    }
}

// --- Servlet 6: WelcomeServlet (/welcome, /login-error) ---
@WebServlet(urlPatterns = {"/welcome", "/login-error"})
class WelcomeServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setContentType("text/html");
        PrintWriter out = resp.getWriter();

        String error = (String) req.getAttribute("error");
        if (error != null) {
            out.println("<p style='color:red;'>" + error + "</p>");
            out.println("<a href='/login.html'>Try Again</a> | <a href='/'>Back to Menu</a>");
        } else {
            String name = (String) req.getAttribute("name");
            out.println("<h1>Welcome, " + name + "!</h1>");
            out.println("<a href='/'>Back to Menu</a>");
        }
    }
}

// --- Servlet 7: RegisterServlet (/register) ---
@WebServlet("/register")
class RegisterServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String name = req.getParameter("name");
        String gender = req.getParameter("gender");
        String[] skills = req.getParameterValues("skill");
        String city = req.getParameter("city");

        resp.setContentType("text/html");
        PrintWriter out = resp.getWriter();
        out.println("<h2>Registration Details</h2>");
        out.println("<p><b>Name:</b> " + name + "</p>");
        out.println("<p><b>Gender:</b> " + gender + "</p>");
        out.println("<p><b>Skills:</b> " + (skills != null ? Arrays.toString(skills) : "None") + "</p>");
        out.println("<p><b>City:</b> " + city + "</p>");
        out.println("<a href='/'>Back to Menu</a>");
    }
}

// --- Servlet 8: CookieServlet (/cookie) ---
@WebServlet("/cookie")
class CookieServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setContentType("text/html");
        PrintWriter out = resp.getWriter();
        String action = req.getParameter("action");

        if ("create".equals(action)) {
            Cookie c = new Cookie("username", "asha");
            c.setMaxAge(7 * 24 * 60 * 60);
            c.setPath("/");
            c.setHttpOnly(true);
            resp.addCookie(c);
            out.println("<p>Cookie <b>username=asha</b> created!</p>");
        } else if ("delete".equals(action)) {
            Cookie del = new Cookie("username", "");
            del.setMaxAge(0);
            del.setPath("/");
            resp.addCookie(del);
            out.println("<p>Cookie <b>username</b> deleted!</p>");
        } else {
            Cookie[] cookies = req.getCookies();
            String foundUser = null;
            if (cookies != null) {
                for (Cookie k : cookies) {
                    if (k.getName().equals("username")) {
                        foundUser = k.getValue();
                        System.out.println("Welcome back " + foundUser);
                    }
                }
            }
            if (foundUser != null) {
                out.println("<h2>Welcome back, " + foundUser + "!</h2>");
            } else {
                out.println("<p>No 'username' cookie found.</p>");
            }
        }

        out.println("<hr>");
        out.println("<a href='/cookie?action=create'>Create Cookie</a> | ");
        out.println("<a href='/cookie'>Read Cookie</a> | ");
        out.println("<a href='/cookie?action=delete'>Delete Cookie</a> | ");
        out.println("<a href='/'>Back to Menu</a>");
    }
}