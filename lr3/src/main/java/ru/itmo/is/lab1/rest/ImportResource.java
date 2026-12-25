package ru.itmo.is.lab1.rest;

import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import java.io.InputStream;
import java.util.*;
import ru.itmo.is.lab1.service.*;
import ru.itmo.is.lab1.dto.ImportResult;

@Path("imports")
@Produces(MediaType.APPLICATION_JSON)
public class ImportResource {
    @Inject ImportCoordinator coordinator;
    @Inject ImportHistory history;
    @Context HttpServletRequest request;

    @POST
    @Path("routes")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response uploadRoutes(InputStream file) {
        ImportResult result = coordinator.execute(login(), "routes", file);

        return created(result.id(), result.added());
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
        ImportResult result = coordinator.execute(login(), "locations", file);

        return created(result.id(), result.added());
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
        ImportResult result = coordinator.execute(login(), "coordinates", file);

        return created(result.id(), result.added());
    }

    @GET
    @Path("coordinates")
    public List<Map<String, Object>> coordinatesHistory() {
        return history.list(login(), "coordinates");
    }

    @GET
    @Path("{id}/file")
    @Produces(MediaType.APPLICATION_OCTET_STREAM)
    public Response download(@PathParam("id") long id) {
        byte[] data = coordinator.download(id, login());

        return Response.ok(data)
                .header(
                        "Content-Disposition",
                        "attachment; filename=\"import-" + id + ".json\""
                )
                .build();
    }

    private String login() {
        return (String) request.getAttribute("route.login");
    }

    private Response created(long operationId, int addedObjects) {
        return Response.status(Response.Status.CREATED)
                .entity(Map.of("id", operationId, "added", addedObjects)).build();
    }
}
