package ru.itmo.is.lab1.rest;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import ru.itmo.is.lab1.dto.CoordinatesDto;
import ru.itmo.is.lab1.service.CoordinatesService;

@Path("coordinates")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CoordinatesResource {
    @Inject
    CoordinatesService service;

    @GET
    public List<CoordinatesDto> all() {
        return service.all();
    }

    @POST
    public Response create(@NotNull(message = "Пустой запрос") @Valid CoordinatesDto d) {
        return Response.status(Response.Status.CREATED).entity(service.create(d)).build();
    }

    @DELETE
    @Path("{id}")
    public void delete(@PathParam("id") long id) {
        service.delete(id);
    }
}
