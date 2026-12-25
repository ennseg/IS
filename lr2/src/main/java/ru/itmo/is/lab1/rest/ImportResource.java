package ru.itmo.is.lab1.rest;

import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import java.io.InputStream;
import java.util.*;
import ru.itmo.is.lab1.service.*;

@Path("imports")
@Produces(MediaType.APPLICATION_JSON)
public class ImportResource {
    @Inject ImportData importData;
    @Inject ImportHistory history;
    @Context HttpServletRequest request;

    @POST
    @Path("routes")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response uploadRoutes(InputStream file) {
        long operationId = history.save(login(), "routes");
        try {
            int addedObjects = importData.importRoutes(operationId, file);
            return created(operationId, addedObjects);
        } catch (RuntimeException e) {
            history.failure(operationId);
            throw e;
        }
    }

    @GET
    @Path("routes")
    public List<Map<String, Object>> routesHistory() {
        return history.list(login(), "routes");
    }

    @POST
    @Path("locations")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response uploadLocations(InputStream file) {
        long operationId = history.save(login(), "locations");
        try {
            int addedObjects = importData.importLocations(operationId, file);
            return created(operationId, addedObjects);
        } catch (RuntimeException e) {
            history.failure(operationId);
            throw e;
        }
    }

    @GET
    @Path("locations")
    public List<Map<String, Object>> locationsHistory() {
        return history.list(login(), "locations");
    }

    @POST
    @Path("coordinates")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response uploadCoordinates(InputStream file) {
        long operationId = history.save(login(), "coordinates");
        try {
            int addedObjects = importData.importCoordinates(operationId, file);
            return created(operationId, addedObjects);
        } catch (RuntimeException e) {
            history.failure(operationId);
            throw e;
        }
    }

    @GET
    @Path("coordinates")
    public List<Map<String, Object>> coordinatesHistory() {
        return history.list(login(), "coordinates");
    }

    private String login() {
        return (String) request.getAttribute("route.login");
    }

    private Response created(long operationId, int addedObjects) {
        return Response.status(Response.Status.CREATED)
                .entity(Map.of("id", operationId, "added", addedObjects)).build();
    }
}
