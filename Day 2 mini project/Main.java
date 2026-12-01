import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.servlet.DispatcherType;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.RequestDispatcher;
import javax.servlet.Servlet;
import javax.servlet.ServletConfig;
import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.http.HttpSessionEvent;
import javax.servlet.http.HttpSessionListener;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EventListener;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Standalone pure-JDK launcher that parses src/main/webapp/WEB-INF/web.xml
 * and runs the BookStore Servlets, Filters, and Listeners on an embedded HTTP server.
 */
public class Main {

    private static final String CONTEXT_PATH = "/BookStore";
    private static final int DEFAULT_PORT = 8080;

    public static void main(String[] args) throws Exception {
        int port = resolvePort(args);
        Path webAppRoot = locateWebAppRoot();

        MiniContainer container = new MiniContainer(CONTEXT_PATH, webAppRoot);
        container.start(port);
    }

    private static int resolvePort(String[] args) {
        if (args.length > 0) {
            return Integer.parseInt(args[0]);
        }
        String envPort = System.getenv("PORT");
        if (envPort != null && !envPort.isBlank()) {
            return Integer.parseInt(envPort.trim());
        }
        return DEFAULT_PORT;
    }

    private static Path locateWebAppRoot() {
        Path direct = Paths.get("src", "main", "webapp");
        if (Files.isDirectory(direct)) {
            return direct.toAbsolutePath().normalize();
        }
        Path nested = Paths.get("BookStore", "src", "main", "webapp");
        if (Files.isDirectory(nested)) {
            return nested.toAbsolutePath().normalize();
        }
        throw new IllegalStateException("Could not find src/main/webapp directory from " + Paths.get("").toAbsolutePath());
    }

    private static final class MiniContainer {
        private final String contextPath;
        private final Path webAppRoot;
        private final MiniServletContext servletContext;
        private final Map<String, String> contextParams = new LinkedHashMap<>();
        private final List<ServletContextListener> contextListeners = new ArrayList<>();
        private final List<HttpSessionListener> sessionListeners = new ArrayList<>();
        private final List<FilterHolder> filters = new ArrayList<>();
        private final Map<String, ServletHolder> servletsByName = new LinkedHashMap<>();
        private final Map<String, ServletHolder> exactServletMappings = new LinkedHashMap<>();
        private final Map<Integer, String> errorCodePages = new HashMap<>();
        private String exceptionErrorPage;
        private String welcomeFile = "index.html";
        private int sessionTimeoutMinutes = 30;
        private final Map<String, MiniSession> sessions = new ConcurrentHashMap<>();

        MiniContainer(String contextPath, Path webAppRoot) {
            this.contextPath = contextPath;
            this.webAppRoot = webAppRoot;
            this.servletContext = new MiniServletContext();
        }

        void start(int port) throws Exception {
            loadWebXml();

            for (ServletContextListener listener : contextListeners) {
                listener.contextInitialized(new ServletContextEvent(servletContext));
            }

            for (FilterHolder holder : filters) {
                holder.filter.init(new SimpleFilterConfig(holder.name, holder.initParams));
            }

            List<ServletHolder> orderedServlets = new ArrayList<>(servletsByName.values());
            orderedServlets.sort(Comparator.comparingInt(s -> s.loadOnStartup));
            for (ServletHolder holder : orderedServlets) {
                if (holder.loadOnStartup >= 0) {
                    ensureServletInitialized(holder);
                }
            }

            ScheduledExecutorService reaper = Executors.newSingleThreadScheduledExecutor(r -> {
                Thread t = new Thread(r, "session-reaper");
                t.setDaemon(true);
                return t;
            });
            reaper.scheduleAtFixedRate(this::evictExpiredSessions, 1, 1, TimeUnit.MINUTES);

            HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
            server.setExecutor(Executors.newFixedThreadPool(8));
            server.createContext("/", exchange -> {
                String path = exchange.getRequestURI().getRawPath();
                if ("/".equals(path)) {
                    exchange.getResponseHeaders().set("Location", contextPath + "/");
                    exchange.sendResponseHeaders(302, -1);
                    exchange.close();
                    return;
                }
                if (!path.equals(contextPath) && !path.startsWith(contextPath + "/")) {
                    byte[] msg = "404 Not Found. Visit /BookStore/".getBytes(StandardCharsets.UTF_8);
                    exchange.sendResponseHeaders(404, msg.length);
                    try (OutputStream os = exchange.getResponseBody()) {
                        os.write(msg);
                    }
                    return;
                }
                handleExchange(exchange);
            });

            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                System.out.println("[MiniContainer] Shutting down...");
                server.stop(0);
                reaper.shutdownNow();
                destroyAll();
            }));

            server.start();
            System.out.println("============================================================");
            System.out.println(" BookStore running at: http://localhost:" + port + contextPath + "/");
            System.out.println(" Demo credentials:");
            System.out.println("   admin   / admin123");
            System.out.println("   student / book123");
            System.out.println("   alice   / alice123");
            System.out.println(" Press Ctrl+C to stop.");
            System.out.println("============================================================");
        }

        private void destroyAll() {
            for (ServletHolder holder : servletsByName.values()) {
                if (holder.initialized) {
                    holder.servlet.destroy();
                }
            }
            for (FilterHolder holder : filters) {
                holder.filter.destroy();
            }
            for (ServletContextListener listener : contextListeners) {
                listener.contextDestroyed(new ServletContextEvent(servletContext));
            }
        }

        private void evictExpiredSessions() {
            if (sessionTimeoutMinutes <= 0) {
                return;
            }
            long maxIdleMs = sessionTimeoutMinutes * 60_000L;
            long now = System.currentTimeMillis();
            for (MiniSession session : new ArrayList<>(sessions.values())) {
                if (now - session.lastAccessedAt > maxIdleMs) {
                    session.invalidate();
                }
            }
        }

        private synchronized void ensureServletInitialized(ServletHolder holder) throws ServletException {
            if (!holder.initialized) {
                holder.servlet.init(new SimpleServletConfig(holder.name, holder.initParams));
                holder.initialized = true;
            }
        }

        private void loadWebXml() throws Exception {
            Path webXmlPath = webAppRoot.resolve("WEB-INF").resolve("web.xml");
            Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(webXmlPath.toFile());
            Element root = doc.getDocumentElement();

            NodeList ctxParams = root.getElementsByTagName("context-param");
            for (int i = 0; i < ctxParams.getLength(); i++) {
                Element el = (Element) ctxParams.item(i);
                contextParams.put(textOf(el, "param-name"), textOf(el, "param-value"));
            }

            NodeList listenerNodes = root.getElementsByTagName("listener");
            for (int i = 0; i < listenerNodes.getLength(); i++) {
                String cls = textOf((Element) listenerNodes.item(i), "listener-class");
                EventListener listener = (EventListener) Class.forName(cls).getDeclaredConstructor().newInstance();
                if (listener instanceof ServletContextListener) {
                    contextListeners.add((ServletContextListener) listener);
                }
                if (listener instanceof HttpSessionListener) {
                    sessionListeners.add((HttpSessionListener) listener);
                }
            }

            Map<String, FilterHolder> filterByName = new LinkedHashMap<>();
            NodeList filterNodes = root.getElementsByTagName("filter");
            for (int i = 0; i < filterNodes.getLength(); i++) {
                Element el = (Element) filterNodes.item(i);
                String name = textOf(el, "filter-name");
                String cls = textOf(el, "filter-class");
                Filter filter = (Filter) Class.forName(cls).getDeclaredConstructor().newInstance();
                filterByName.put(name, new FilterHolder(name, filter, readInitParams(el)));
            }

            NodeList filterMappings = root.getElementsByTagName("filter-mapping");
            for (int i = 0; i < filterMappings.getLength(); i++) {
                Element el = (Element) filterMappings.item(i);
                String name = textOf(el, "filter-name");
                String pattern = textOf(el, "url-pattern");
                FilterHolder holder = filterByName.get(name);
                if (holder != null) {
                    holder.urlPatterns.add(pattern);
                    filters.add(holder);
                }
            }

            NodeList servletNodes = root.getElementsByTagName("servlet");
            for (int i = 0; i < servletNodes.getLength(); i++) {
                Element el = (Element) servletNodes.item(i);
                String name = textOf(el, "servlet-name");
                String cls = textOf(el, "servlet-class");
                String startupText = textOf(el, "load-on-startup");
                int startup = startupText != null && !startupText.isBlank() ? Integer.parseInt(startupText.trim()) : Integer.MAX_VALUE;
                Servlet servlet = (Servlet) Class.forName(cls).getDeclaredConstructor().newInstance();
                servletsByName.put(name, new ServletHolder(name, servlet, readInitParams(el), startup));
            }

            NodeList servletMappings = root.getElementsByTagName("servlet-mapping");
            for (int i = 0; i < servletMappings.getLength(); i++) {
                Element el = (Element) servletMappings.item(i);
                String name = textOf(el, "servlet-name");
                String pattern = textOf(el, "url-pattern");
                ServletHolder holder = servletsByName.get(name);
                if (holder != null) {
                    exactServletMappings.put(pattern, holder);
                }
            }

            NodeList welcomeNodes = root.getElementsByTagName("welcome-file");
            if (welcomeNodes.getLength() > 0) {
                welcomeFile = welcomeNodes.item(0).getTextContent().trim();
            }

            NodeList timeoutNodes = root.getElementsByTagName("session-timeout");
            if (timeoutNodes.getLength() > 0) {
                sessionTimeoutMinutes = Integer.parseInt(timeoutNodes.item(0).getTextContent().trim());
            }

            NodeList errorNodes = root.getElementsByTagName("error-page");
            for (int i = 0; i < errorNodes.getLength(); i++) {
                Element el = (Element) errorNodes.item(i);
                String code = textOf(el, "error-code");
                String location = textOf(el, "location");
                if (code != null) {
                    errorCodePages.put(Integer.parseInt(code.trim()), location);
                } else if (textOf(el, "exception-type") != null) {
                    exceptionErrorPage = location;
                }
            }
        }

        private Map<String, String> readInitParams(Element parent) {
            Map<String, String> params = new LinkedHashMap<>();
            NodeList nodes = parent.getElementsByTagName("init-param");
            for (int i = 0; i < nodes.getLength(); i++) {
                Element el = (Element) nodes.item(i);
                params.put(textOf(el, "param-name"), textOf(el, "param-value"));
            }
            return params;
        }

        private String textOf(Element el, String tag) {
            NodeList list = el.getElementsByTagName(tag);
            if (list.getLength() == 0) {
                return null;
            }
            return list.item(0).getTextContent().trim();
        }

        private void handleExchange(HttpExchange exchange) throws IOException {
            String rawPath = exchange.getRequestURI().getRawPath();
            String relativeUri = rawPath.substring(contextPath.length());
            if (relativeUri.isEmpty()) {
                exchange.getResponseHeaders().set("Location", contextPath + "/");
                exchange.sendResponseHeaders(302, -1);
                exchange.close();
                return;
            }

            String pathSessionId = null;
            String cleanRelative = relativeUri;
            int semiIdx = relativeUri.indexOf(";jsessionid=");
            if (semiIdx >= 0) {
                pathSessionId = relativeUri.substring(semiIdx + ";jsessionid=".length());
                cleanRelative = relativeUri.substring(0, semiIdx);
            }

            String queryString = exchange.getRequestURI().getRawQuery();
            Map<String, String> params = new LinkedHashMap<>();
            parseQueryParams(queryString, params);
            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                String contentType = exchange.getRequestHeaders().getFirst("Content-Type");
                if (contentType != null && contentType.toLowerCase().contains("application/x-www-form-urlencoded")) {
                    String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                    parseQueryParams(body, params);
                }
            }

            Cookie[] cookies = parseCookies(exchange.getRequestHeaders().get("Cookie"));
            String requestedSessionId = findCookie(cookies, "JSESSIONID");
            boolean sessionFromCookie = requestedSessionId != null;
            if (requestedSessionId == null) {
                requestedSessionId = pathSessionId;
            }

            MiniHttpRequest req = new MiniHttpRequest(
                    exchange.getRequestMethod(),
                    rawPath,
                    queryString,
                    exchange.getRequestHeaders(),
                    params,
                    cookies,
                    requestedSessionId,
                    sessionFromCookie
            );
            MiniHttpResponse resp = new MiniHttpResponse(req);

            final String targetUri = cleanRelative;
            try {
                List<Filter> matchingFilters = matchFilters(targetUri);
                FilterChain terminalChain = (r, s) -> dispatchTarget(targetUri, (MiniHttpRequest) r, (MiniHttpResponse) s);
                FilterChain chain = buildChain(matchingFilters, terminalChain);
                chain.doFilter(req, resp);
            } catch (Throwable ex) {
                ex.printStackTrace();
                if (!resp.committed && exceptionErrorPage != null) {
                    resp.resetBuffer();
                    req.setAttribute(RequestDispatcher.ERROR_STATUS_CODE, 500);
                    req.setAttribute(RequestDispatcher.ERROR_MESSAGE, ex.getMessage());
                    req.setAttribute(RequestDispatcher.ERROR_REQUEST_URI, rawPath);
                    req.setAttribute(RequestDispatcher.ERROR_EXCEPTION, ex);
                    req.dispatcherType = DispatcherType.ERROR;
                    try {
                        dispatchTarget(exceptionErrorPage, req, resp);
                    } catch (ServletException ignored) {
                        resp.setStatus(500);
                    }
                } else {
                    resp.setStatus(500);
                }
            } finally {
                writeResponse(exchange, resp);
            }
        }

        private void dispatchTarget(String relativePath, MiniHttpRequest req, MiniHttpResponse resp)
                throws ServletException, IOException {
            String targetPath = "/".equals(relativePath) ? "/" + welcomeFile : relativePath;
            ServletHolder holder = exactServletMappings.get(targetPath);
            if (holder != null) {
                ensureServletInitialized(holder);
                holder.servlet.service(req, resp);
                return;
            }

            Path staticFile = webAppRoot.resolve(targetPath.startsWith("/") ? targetPath.substring(1) : targetPath).normalize();
            if (staticFile.startsWith(webAppRoot)
                    && !staticFile.startsWith(webAppRoot.resolve("WEB-INF"))
                    && Files.isRegularFile(staticFile)) {
                byte[] bytes = Files.readAllBytes(staticFile);
                resp.setContentType(guessContentType(staticFile.getFileName().toString()));
                resp.writeRawBytes(bytes);
                return;
            }

            resp.sendError(404, "Resource not found: " + req.getRequestURI());
        }

        private String guessContentType(String filename) {
            if (filename.endsWith(".css")) return "text/css;charset=UTF-8";
            if (filename.endsWith(".html")) return "text/html;charset=UTF-8";
            if (filename.endsWith(".js")) return "application/javascript;charset=UTF-8";
            return "application/octet-stream";
        }

        private List<Filter> matchFilters(String relativePath) {
            List<Filter> matched = new ArrayList<>();
            for (FilterHolder holder : filters) {
                for (String pattern : holder.urlPatterns) {
                    if ("/*".equals(pattern) || pattern.equals(relativePath)) {
                        matched.add(holder.filter);
                        break;
                    }
                }
            }
            return matched;
        }

        private FilterChain buildChain(List<Filter> matched, FilterChain terminal) {
            FilterChain current = terminal;
            for (int i = matched.size() - 1; i >= 0; i--) {
                Filter filter = matched.get(i);
                FilterChain next = current;
                current = (req, resp) -> filter.doFilter(req, resp, next);
            }
            return current;
        }

        private void writeResponse(HttpExchange exchange, MiniHttpResponse resp) throws IOException {
            Headers outHeaders = exchange.getResponseHeaders();
            for (Map.Entry<String, String> entry : resp.headers.entrySet()) {
                outHeaders.set(entry.getKey(), entry.getValue());
            }
            for (String setCookie : resp.setCookieHeaders) {
                outHeaders.add("Set-Cookie", setCookie);
            }
            if (resp.contentType != null) {
                outHeaders.set("Content-Type", resp.contentType);
            }
            byte[] payload = resp.getPayloadBytes();
            if (resp.status == 302 && payload.length == 0) {
                exchange.sendResponseHeaders(302, -1);
            } else {
                exchange.sendResponseHeaders(resp.status, payload.length);
                if (payload.length > 0) {
                    try (OutputStream os = exchange.getResponseBody()) {
                        os.write(payload);
                    }
                }
            }
            exchange.close();
        }

        private void parseQueryParams(String query, Map<String, String> target) {
            if (query == null || query.isEmpty()) {
                return;
            }
            for (String pair : query.split("&")) {
                if (pair.isEmpty()) continue;
                int eq = pair.indexOf('=');
                String key = eq >= 0 ? urlDecode(pair.substring(0, eq)) : urlDecode(pair);
                String val = eq >= 0 ? urlDecode(pair.substring(eq + 1)) : "";
                target.put(key, val);
            }
        }

        private String urlDecode(String s) {
            return URLDecoder.decode(s, StandardCharsets.UTF_8);
        }

        private Cookie[] parseCookies(List<String> cookieHeaders) {
            if (cookieHeaders == null || cookieHeaders.isEmpty()) {
                return null;
            }
            List<Cookie> list = new ArrayList<>();
            for (String header : cookieHeaders) {
                for (String part : header.split(";")) {
                    String trimmed = part.trim();
                    int eq = trimmed.indexOf('=');
                    if (eq > 0) {
                        list.add(new Cookie(trimmed.substring(0, eq).trim(), trimmed.substring(eq + 1).trim()));
                    }
                }
            }
            return list.toArray(new Cookie[0]);
        }

        private String findCookie(Cookie[] cookies, String name) {
            if (cookies == null) return null;
            for (Cookie c : cookies) {
                if (name.equals(c.getName())) {
                    return c.getValue();
                }
            }
            return null;
        }

        private final class MiniServletContext implements ServletContext {
            private final Map<String, Object> attributes = new ConcurrentHashMap<>();

            @Override
            public String getInitParameter(String name) {
                return contextParams.get(name);
            }

            @Override
            public Object getAttribute(String name) {
                return attributes.get(name);
            }

            @Override
            public void setAttribute(String name, Object object) {
                attributes.put(name, object);
            }

            @Override
            public void removeAttribute(String name) {
                attributes.remove(name);
            }

            @Override
            public void log(String msg) {
                System.out.println(msg);
            }

            @Override
            public void log(String message, Throwable throwable) {
                System.out.println(message);
                if (throwable != null) {
                    throwable.printStackTrace();
                }
            }

            @Override
            public String getContextPath() {
                return contextPath;
            }
        }

        private final class SimpleFilterConfig implements FilterConfig {
            private final String name;
            private final Map<String, String> initParams;

            SimpleFilterConfig(String name, Map<String, String> initParams) {
                this.name = name;
                this.initParams = initParams;
            }

            @Override
            public String getFilterName() { return name; }

            @Override
            public ServletContext getServletContext() { return servletContext; }

            @Override
            public String getInitParameter(String param) { return initParams.get(param); }
        }

        private final class SimpleServletConfig implements ServletConfig {
            private final String name;
            private final Map<String, String> initParams;

            SimpleServletConfig(String name, Map<String, String> initParams) {
                this.name = name;
                this.initParams = initParams;
            }

            @Override
            public String getServletName() { return name; }

            @Override
            public ServletContext getServletContext() { return servletContext; }

            @Override
            public String getInitParameter(String param) { return initParams.get(param); }
        }

        private final class MiniSession implements HttpSession {
            private final String id = UUID.randomUUID().toString().replace("-", "");
            private final Map<String, Object> attributes = new ConcurrentHashMap<>();
            private volatile boolean valid = true;
            private volatile long lastAccessedAt = System.currentTimeMillis();

            @Override
            public String getId() { return id; }

            @Override
            public ServletContext getServletContext() { return servletContext; }

            @Override
            public Object getAttribute(String name) {
                checkValid();
                return attributes.get(name);
            }

            @Override
            public void setAttribute(String name, Object value) {
                checkValid();
                if (value == null) {
                    attributes.remove(name);
                } else {
                    attributes.put(name, value);
                }
            }

            @Override
            public void removeAttribute(String name) {
                checkValid();
                attributes.remove(name);
            }

            @Override
            public void invalidate() {
                if (!valid) {
                    return;
                }
                valid = false;
                sessions.remove(id);
                for (HttpSessionListener listener : sessionListeners) {
                    listener.sessionDestroyed(new HttpSessionEvent(this));
                }
            }

            private void checkValid() {
                if (!valid) {
                    throw new IllegalStateException("Session already invalidated");
                }
                lastAccessedAt = System.currentTimeMillis();
            }
        }

        private final class MiniHttpRequest implements HttpServletRequest {
            private final String method;
            private final String requestURI;
            private final String queryString;
            private final Headers headers;
            private final Map<String, String> parameters;
            private final Cookie[] cookies;
            private final Map<String, Object> attributes = new HashMap<>();
            private String requestedSessionId;
            private boolean sessionFromCookie;
            private MiniSession currentSession;
            private DispatcherType dispatcherType = DispatcherType.REQUEST;
            private MiniHttpResponse boundResponse;

            MiniHttpRequest(String method, String requestURI, String queryString, Headers headers,
                            Map<String, String> parameters, Cookie[] cookies,
                            String requestedSessionId, boolean sessionFromCookie) {
                this.method = method;
                this.requestURI = requestURI;
                this.queryString = queryString;
                this.headers = headers;
                this.parameters = parameters;
                this.cookies = cookies;
                this.requestedSessionId = requestedSessionId;
                this.sessionFromCookie = sessionFromCookie;
                if (requestedSessionId != null) {
                    MiniSession existing = sessions.get(requestedSessionId);
                    if (existing != null && existing.valid) {
                        existing.lastAccessedAt = System.currentTimeMillis();
                        this.currentSession = existing;
                    }
                }
            }

            @Override
            public String getMethod() { return method; }

            @Override
            public String getRequestURI() { return requestURI; }

            @Override
            public String getQueryString() { return queryString; }

            @Override
            public String getContextPath() { return contextPath; }

            @Override
            public String getHeader(String name) { return headers.getFirst(name); }

            @Override
            public Cookie[] getCookies() { return cookies; }

            @Override
            public HttpSession getSession() { return getSession(true); }

            @Override
            public HttpSession getSession(boolean create) {
                if (currentSession != null && currentSession.valid) {
                    return currentSession;
                }
                if (!create) {
                    return null;
                }
                MiniSession created = new MiniSession();
                sessions.put(created.getId(), created);
                currentSession = created;
                requestedSessionId = created.getId();
                sessionFromCookie = false;
                if (boundResponse != null) {
                    Cookie sessionCookie = new Cookie("JSESSIONID", created.getId());
                    sessionCookie.setPath(contextPath);
                    sessionCookie.setHttpOnly(true);
                    boundResponse.addCookie(sessionCookie);
                }
                for (HttpSessionListener listener : sessionListeners) {
                    listener.sessionCreated(new HttpSessionEvent(created));
                }
                return created;
            }

            @Override
            public Object getAttribute(String name) { return attributes.get(name); }

            @Override
            public void setAttribute(String name, Object o) { attributes.put(name, o); }

            @Override
            public void removeAttribute(String name) { attributes.remove(name); }

            @Override
            public String getParameter(String name) { return parameters.get(name); }

            @Override
            public DispatcherType getDispatcherType() { return dispatcherType; }

            @Override
            public RequestDispatcher getRequestDispatcher(String path) {
                return new MiniRequestDispatcher(path);
            }
        }

        private final class MiniHttpResponse implements HttpServletResponse {
            private final MiniHttpRequest req;
            private int status = 200;
            private String contentType;
            private final Map<String, String> headers = new LinkedHashMap<>();
            private final List<String> setCookieHeaders = new ArrayList<>();
            private ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            private PrintWriter writer;
            private byte[] rawBytes;
            private boolean committed;

            MiniHttpResponse(MiniHttpRequest req) {
                this.req = req;
                req.boundResponse = this;
            }

            @Override
            public void setStatus(int sc) { this.status = sc; }

            @Override
            public int getStatus() { return status; }

            @Override
            public void setContentType(String type) {
                if (req.dispatcherType != DispatcherType.INCLUDE) {
                    this.contentType = type;
                }
            }

            @Override
            public void setHeader(String name, String value) { headers.put(name, value); }

            @Override
            public void setDateHeader(String name, long date) { headers.put(name, String.valueOf(date)); }

            @Override
            public PrintWriter getWriter() {
                if (writer == null) {
                    writer = new PrintWriter(new OutputStreamWriter(buffer, StandardCharsets.UTF_8), true);
                }
                return writer;
            }

            @Override
            public void addCookie(Cookie cookie) {
                StringBuilder sb = new StringBuilder();
                sb.append(cookie.getName()).append('=').append(cookie.getValue() != null ? cookie.getValue() : "");
                if (cookie.getPath() != null) {
                    sb.append("; Path=").append(cookie.getPath());
                }
                if (cookie.getMaxAge() >= 0) {
                    sb.append("; Max-Age=").append(cookie.getMaxAge());
                }
                if (cookie.isHttpOnly()) {
                    sb.append("; HttpOnly");
                }
                setCookieHeaders.add(sb.toString());
            }

            @Override
            public void sendError(int sc) throws IOException {
                sendError(sc, null);
            }

            @Override
            public void sendError(int sc, String msg) throws IOException {
                resetBuffer();
                this.status = sc;
                String errorLocation = errorCodePages.get(sc);
                if (errorLocation != null) {
                    req.setAttribute(RequestDispatcher.ERROR_STATUS_CODE, sc);
                    req.setAttribute(RequestDispatcher.ERROR_MESSAGE, msg);
                    req.setAttribute(RequestDispatcher.ERROR_REQUEST_URI, req.getRequestURI());
                    DispatcherType prev = req.dispatcherType;
                    req.dispatcherType = DispatcherType.ERROR;
                    try {
                        dispatchTarget(errorLocation, req, this);
                    } catch (ServletException e) {
                        throw new IOException(e);
                    } finally {
                        req.dispatcherType = prev;
                    }
                } else {
                    setContentType("text/plain;charset=UTF-8");
                    getWriter().println("HTTP " + sc + (msg != null ? ": " + msg : ""));
                }
                committed = true;
            }

            @Override
            public void sendRedirect(String location) {
                resetBuffer();
                this.status = 302;
                headers.put("Location", location);
                committed = true;
            }

            @Override
            public String encodeURL(String url) {
                return appendSessionIdIfNeeded(url);
            }

            @Override
            public String encodeRedirectURL(String url) {
                return appendSessionIdIfNeeded(url);
            }

            private String appendSessionIdIfNeeded(String url) {
                if (url == null || req.currentSession == null || !req.currentSession.valid || req.sessionFromCookie) {
                    return url;
                }
                if (url.contains(";jsessionid=")) {
                    return url;
                }
                int qIdx = url.indexOf('?');
                if (qIdx >= 0) {
                    return url.substring(0, qIdx) + ";jsessionid=" + req.currentSession.getId() + url.substring(qIdx);
                }
                return url + ";jsessionid=" + req.currentSession.getId();
            }

            void writeRawBytes(byte[] bytes) {
                this.rawBytes = bytes;
            }

            void resetBuffer() {
                if (writer != null) {
                    writer.flush();
                }
                buffer = new ByteArrayOutputStream();
                writer = null;
                rawBytes = null;
            }

            byte[] getPayloadBytes() {
                if (rawBytes != null) {
                    return rawBytes;
                }
                if (writer != null) {
                    writer.flush();
                }
                return buffer.toByteArray();
            }
        }

        private final class MiniRequestDispatcher implements RequestDispatcher {
            private final String path;

            MiniRequestDispatcher(String path) {
                this.path = path;
            }

            @Override
            public void forward(ServletRequest request, ServletResponse response)
                    throws ServletException, IOException {
                MiniHttpRequest req = (MiniHttpRequest) request;
                MiniHttpResponse resp = (MiniHttpResponse) response;
                resp.resetBuffer();
                DispatcherType prev = req.dispatcherType;
                req.dispatcherType = DispatcherType.FORWARD;
                try {
                    dispatchTarget(path, req, resp);
                } finally {
                    req.dispatcherType = prev;
                }
            }

            @Override
            public void include(ServletRequest request, ServletResponse response)
                    throws ServletException, IOException {
                MiniHttpRequest req = (MiniHttpRequest) request;
                MiniHttpResponse resp = (MiniHttpResponse) response;
                DispatcherType prev = req.dispatcherType;
                req.dispatcherType = DispatcherType.INCLUDE;
                try {
                    dispatchTarget(path, req, resp);
                } finally {
                    req.dispatcherType = prev;
                }
            }
        }

        private static final class FilterHolder {
            final String name;
            final Filter filter;
            final Map<String, String> initParams;
            final List<String> urlPatterns = new ArrayList<>();

            FilterHolder(String name, Filter filter, Map<String, String> initParams) {
                this.name = name;
                this.filter = filter;
                this.initParams = initParams;
            }
        }

        private static final class ServletHolder {
            final String name;
            final Servlet servlet;
            final Map<String, String> initParams;
            final int loadOnStartup;
            boolean initialized;

            ServletHolder(String name, Servlet servlet, Map<String, String> initParams, int loadOnStartup) {
                this.name = name;
                this.servlet = servlet;
                this.initParams = initParams;
                this.loadOnStartup = loadOnStartup;
            }
        }
    }
}
