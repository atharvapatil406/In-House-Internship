package javax.servlet.http;

public class Cookie {
    private final String name;
    private String value;
    private int maxAge = -1;
    private String path;
    private boolean httpOnly;

    public Cookie(String name, String value) {
        this.name = name;
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public int getMaxAge() {
        return maxAge;
    }

    public void setMaxAge(int expiry) {
        this.maxAge = expiry;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String uri) {
        this.path = uri;
    }

    public boolean isHttpOnly() {
        return httpOnly;
    }

    public void setHttpOnly(boolean isHttpOnly) {
        this.httpOnly = isHttpOnly;
    }
}
