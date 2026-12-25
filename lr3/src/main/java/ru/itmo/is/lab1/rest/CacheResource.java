package ru.itmo.is.lab1.rest;

import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import ru.itmo.is.lab1.entity.Account;
import ru.itmo.is.lab1.interceptors.CacheLoggingSettings;
import ru.itmo.is.lab1.repository.AccountRepository;

import java.util.Map;
import java.util.LinkedHashMap;
import org.ehcache.core.statistics.CacheStatistics;
import ru.itmo.is.lab1.orm.CacheConfiguration;

@Path("cache")
@Produces(MediaType.APPLICATION_JSON)
public class CacheResource {

    @Inject
    CacheLoggingSettings settings;

    @Inject
    AccountRepository accounts;

    @Context
    HttpServletRequest request;

    @POST
    @Path("enable")
    public Map<String, Boolean> enable() {

        checkAdmin();

        settings.setEnabled(true);

        return Map.of("enabled", true);
    }

    @POST
    @Path("disable")
    public Map<String, Boolean> disable() {

        checkAdmin();

        settings.setEnabled(false);

        return Map.of("enabled", false);
    }

    @GET
    @Path("status")
    public Map<String, Boolean> status() {

        checkAdmin();

        return Map.of("enabled", settings.isEnabled());
    }

    @GET
    @Path("statistics")
    public Map<String, Map<String, Long>> statistics() {
        checkAdmin();
        Map<String, Map<String, Long>> result = new LinkedHashMap<>();
        for (String name : new String[]{"coordinates", "location", "route"}) {
            CacheStatistics stats = CacheConfiguration.getStatistics(name);
            result.put(name, Map.of(
                    "hits", stats.getCacheHits(),
                    "misses", stats.getCacheMisses(),
                    "puts", stats.getCachePuts(),
                    "evictions", stats.getCacheEvictions()
            ));
        }
        return result;
    }

    private void checkAdmin() {

        String login = (String) request.getAttribute("route.login");

        Account account = accounts.find(login);

        if (account == null || !account.isAdmin()) {
            throw new ForbiddenException();
        }
    }
}