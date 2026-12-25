package ru.itmo.is.lab1.rest;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import ru.itmo.is.lab1.dto.PageDto;
import ru.itmo.is.lab1.dto.RouteDto;
import ru.itmo.is.lab1.dto.RouteForm;
import ru.itmo.is.lab1.dto.filedto.RouteFile;
import ru.itmo.is.lab1.service.RouteService;

@Path("routes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RouteResource {
    @Inject
    RouteService service;

    @GET
    public PageDto page(@QueryParam("page") @DefaultValue("0") int page,
                        @QueryParam("size") @DefaultValue("10") int size,
                        @QueryParam("sort") @DefaultValue("id") String sort,
                        @QueryParam("dir") @DefaultValue("asc") String dir,
                        @QueryParam("filterField") @DefaultValue("name") String filterField,
                        @QueryParam("filter") String filter) {
        return service.page(page, size, sort, dir, filterField, filter);
    }

    @GET
    @Path("{id}")
    public RouteDto get(@PathParam("id") long id) {
        return service.get(id);
    }

    @POST
    public Response create(@NotNull(message = "Пустой запрос") @Valid RouteForm f) {
        return Response.status(Response.Status.CREATED).entity(service.create(f)).build();
    }

    @PUT
    @Path("{id}")
    public RouteDto update(@PathParam("id") long id, @NotNull(message = "Пустой запрос") @Valid RouteForm f) {
        return service.update(id, f);
    }

    @DELETE
    @Path("{id}")
    public void delete(@PathParam("id") long id) {
        service.delete(id);
    }
}
