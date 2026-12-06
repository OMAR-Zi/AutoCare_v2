package com.autocare.rest.resource;

import com.autocare.rest.dto.MaintenanceDto;
import com.autocare.rest.service.MaintenanceService;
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

@Path("/api")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MaintenanceResource {
    private final MaintenanceService service = new MaintenanceService();

    @GET
    @Path("/maintenances")
    public List<MaintenanceDto> findAll() {
        return service.findAll().stream().map(MaintenanceDto::new).toList();
    }

    @GET
    @Path("/maintenances/{id}")
    public MaintenanceDto findById(@PathParam("id") int id) {
        return new MaintenanceDto(service.findById(id));
    }

    @GET
    @Path("/vehicles/{id}/maintenances")
    public List<MaintenanceDto> findByVehicle(@PathParam("id") int vehicleId) {
        return service.findByVehicleId(vehicleId).stream().map(MaintenanceDto::new).toList();
    }

    @POST
    @Path("/maintenances")
    public Response create(MaintenanceDto dto, @Context UriInfo uriInfo) {
        var created = service.create(dto == null ? null : dto.toModel());
        var location = uriInfo.getBaseUriBuilder()
            .path(MaintenanceResource.class)
            .path(MaintenanceResource.class, "findById")
            .build(created.getId());
        return Response.created(location).entity(new MaintenanceDto(created)).build();
    }

    @PUT
    @Path("/maintenances/{id}")
    public MaintenanceDto update(@PathParam("id") int id, MaintenanceDto dto) {
        return new MaintenanceDto(service.update(id, dto == null ? null : dto.toModel()));
    }

    @DELETE
    @Path("/maintenances/{id}")
    public Response delete(@PathParam("id") int id) {
        service.delete(id);
        return Response.noContent().build();
    }
}
