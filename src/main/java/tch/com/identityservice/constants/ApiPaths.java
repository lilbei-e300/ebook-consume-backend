package tch.com.identityservice.constants;

public class ApiPaths {
    public static final String AUTH_BASE = "/auth";
    public static final String AUTH_TOKEN = AUTH_BASE + "/token";
    public static final String AUTH_INTROSPECT = AUTH_BASE + "/introspect";

    public static final String USERS_BASE = "/users";
    public static final String USER_BY_ID = USERS_BASE + "/{id}";
}