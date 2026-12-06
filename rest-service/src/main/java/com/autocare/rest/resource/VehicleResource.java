package com.autocare.rest.resource;

import com.autocare.rest.dto.VehicleDto;
import com.autocare.rest.service.VehicleService;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import java.util.List;

@Path("/api/vehicles")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class VehicleResource {
    private final VehicleService service = new VehicleService();

    @GET
    public List<VehicleDto> findAll() {
        return service.findAll().stream().map(VehicleDto::new).toList();
    }

    @GET
    @Path("/{id}")
    public VehicleDto findById(@PathParam("id") int id) {
        return new VehicleDto(service.findById(id));
    }

    @POST
    public Response create(VehicleDto dto, @Context UriInfo uriInfo) {
        var created = service.create(dto == null ? null : dto.toModel());
        var location = uriInfo.getBaseUriBuilder()
            .path(VehicleResource.class)
            .path(VehicleResource.class, "findById")
            .build(created.getId());
        return Response.created(location).entity(new VehicleDto(created)).build();
    }

    @PUT
    @Path("/{id}")
    public VehicleDto update(@PathParam("id") int id, VehicleDto dto) {
        return new VehicleDto(service.update(id, dto == null ? null : dto.toModel()));
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") int id) {
        service.delete(id);
        return Response.noContent().build();
    }
}
