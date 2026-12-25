package ru.itmo.is.lab1.rest;

import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import ru.itmo.is.lab1.entity.Account;
import ru.itmo.is.lab1.repository.AccountRepository;
import ru.itmo.is.lab1.service.ImportFailureSettings;

import java.util.Map;

@Path("import-failure")
@Produces(MediaType.APPLICATION_JSON)
public class ImportFailureResource {

    @Inject
    ImportFailureSettings settings;

    @Inject
    AccountRepository accounts;

    @Context
    HttpServletRequest request;

    @POST
    @Path("enable")
    public Map<String, Boolean> enable() {

        checkAdmin();

        settings.enable();

        return Map.of("enabled", true);
    }

    @POST
    @Path("disable")
    public Map<String, Boolean> disable() {

        checkAdmin();

        settings.disable();

        return Map.of("enabled", false);
    }

    @GET
    @Path("status")
    public Map<String, Boolean> status() {

        checkAdmin();

        return Map.of("enabled", settings.isEnabled());
    }

    private void checkAdmin() {

        if (!Boolean.parseBoolean(
                System.getenv("IMPORT_FAILURE_DEMO"))) {

            throw new NotFoundException();
        }

        String login = (String) request.getAttribute("route.login");

        Account account = accounts.find(login);

        if (account == null || !account.isAdmin()) {
            throw new ForbiddenException();
        }
    }
}