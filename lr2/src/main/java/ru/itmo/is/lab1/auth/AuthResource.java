package ru.itmo.is.lab1.auth;

import jakarta.inject.Inject;
import jakarta.servlet.http.*;
import jakarta.servlet.http.Cookie;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import java.util.Map;

@Path("auth")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class AuthResource {
    @Inject AccountService accounts;
    @Context HttpServletRequest request;
    @Context HttpServletResponse response;

    public static class Credentials {
        @NotNull @Pattern(regexp="[a-zA-Z0-9_.-]{3,64}") public String login;
        @NotNull @Size(min=8,max=128) public String password;
    }

    @POST @Path("register")
    public Response register(@Valid @NotNull Credentials form) {
        accounts.register(form.login, form.password);
        return Response.status(201).build();
    }

    @POST @Path("login")
    public Map<String,String> login(@Valid @NotNull Credentials form) throws Exception {
        accounts.authenticate(form.login, form.password);
        cookie(Tokens.issue(form.login), 3600);
        return Map.of("login", form.login);
    }

    @GET @Path("me")
    public Map<String,String> me() {
        return Map.of("login", (String) request.getAttribute("route.login"));
    }

    @POST @Path("logout")
    public void logout() { cookie("", 0); }

    private void cookie(String value, int age) {
        Cookie cookie = new Cookie("route_session", value);
        cookie.setHttpOnly(true);
        cookie.setSecure(request.isSecure());
        cookie.setAttribute("SameSite", "Strict");
        cookie.setPath(request.getContextPath() + "/");
        cookie.setMaxAge(age);
        response.addCookie(cookie);
    }
}
