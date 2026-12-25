package ru.itmo.is.lab1.rest;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import java.util.Map;
import ru.itmo.is.lab1.dto.RouteDto;
import ru.itmo.is.lab1.dto.RouteForm;
import ru.itmo.is.lab1.service.SpecialService;

@Path("special")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SpecialResource {
    @Inject
    SpecialService service;

    @DELETE
    @Path("rating/{rating}")
    public Map<String, Integer> deleteAllByRating(@PathParam("rating") int rating) {
        return Map.of("count", service.deleteAllByRating(rating));
    }

    @DELETE
    @Path("rating/{rating}/one")
    public RouteDto deleteOneByRating(@PathParam("rating") int rating) {
        return service.deleteOneByRating(rating);
    }

    @GET
    @Path("ratings")
    public List<Integer> uniqueRatings() {
        return service.uniqueRatings();
    }

    @GET
    @Path("between")
    public List<RouteDto> between(@QueryParam("from") long fromId,
                                  @QueryParam("to") long toId,
                                  @QueryParam("sort") @DefaultValue("id") String sort,
                                  @QueryParam("dir") @DefaultValue("asc") String dir) {
        return service.between(fromId, toId, sort, dir);
    }

    @POST
    @Path("between")
    public Response addBetween(@NotNull(message = "Пустой запрос") @Valid RouteForm f) {
        return Response.status(Response.Status.CREATED).entity(service.addBetween(f)).build();
    }
}
