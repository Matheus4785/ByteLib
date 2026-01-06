package matheus.bcook.me.model;

public class CookieOptions {

    private String path = "/";
    private String domain;
    private int maxAge = -1;
    private boolean secure = true;
    private boolean httpOnly = true;
    private String sameSite = "Lax";

    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }
    public String getDomain() { return domain; }
    public void setDomain(String domain) { this.domain = domain; }
    public int getMaxAge() { return maxAge; }
    public void setMaxAge(int maxAge) { this.maxAge = maxAge; }
    public boolean isSecure() { return secure; }
    public void setSecure(boolean secure) { this.secure = secure; }
    public boolean isHttpOnly() { return httpOnly; }
    public void setHttpOnly(boolean httpOnly) { this.httpOnly = httpOnly; }
    public String getSameSite() { return sameSite; }
    public void setSameSite(String sameSite) { this.sameSite = sameSite; }
}