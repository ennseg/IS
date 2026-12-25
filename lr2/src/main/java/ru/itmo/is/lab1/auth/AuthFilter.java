package ru.itmo.is.lab1.auth;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.net.URI;

@WebFilter(urlPatterns={"/api/*", "/ws"})
public class AuthFilter implements Filter {
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        var req = (HttpServletRequest) request;
        var res = (HttpServletResponse) response;
        String path = req.getRequestURI().substring(req.getContextPath().length());
        res.setHeader("Cache-Control", "no-store");
        if ("/ws".equals(path)) {
            String origin = req.getHeader("Origin");
            URI uri = URI.create(req.getRequestURL().toString());
            if (!(uri.getScheme() + "://" + uri.getRawAuthority()).equals(origin)) {
                res.sendError(403);
                return;
            }
        } else if (!"GET".equals(req.getMethod()) && !"1".equals(req.getHeader("X-Route-Client"))) {
            res.sendError(403);
            return;
        }
        if (!path.equals("/api/auth/login") && !path.equals("/api/auth/register")) {
            String login = null;
            if (req.getCookies() != null) {
                for (Cookie cookie : req.getCookies()) {
                    if ("route_session".equals(cookie.getName())) login = Tokens.login(cookie.getValue());
                }
            }
            if (login == null) {
                res.setStatus(401);
                res.setContentType("application/json;charset=UTF-8");
                res.getWriter().write("{\"message\":\"Требуется вход\"}");
                return;
            }
            req.setAttribute("route.login", login);
        }
        chain.doFilter(req, res);
    }
}
