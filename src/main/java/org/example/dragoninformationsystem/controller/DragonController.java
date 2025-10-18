package org.example.dragoninformationsystem.controller;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lombok.extern.log4j.Log4j2;
import lombok.extern.slf4j.Slf4j;
import org.example.dragoninformationsystem.dto.ApiResponse;
import org.example.dragoninformationsystem.dto.GetAllRequest;
import org.example.dragoninformationsystem.model.Dragon;
import org.example.dragoninformationsystem.service.DragonService;

import java.util.List;

@Path("/api/dragons")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Log4j2
public class DragonController {

    @Inject
    DragonService dragonService;

    @GET
    public Response getAllDragons(GetAllRequest request) {
        List<Dragon> dragons = dragonService.getAllDragons(request);
        return Response.ok(ApiResponse.success(dragons)).build();
    }

    @GET
    @Path("/{id}")
    public Response getDragonById(@PathParam("id") Long id) {
        Dragon dragon = dragonService.getDragonById(id);
        return Response.ok(ApiResponse.success(dragon)).build();
    }

    @POST
    public Response createDragon(Dragon dragon) {
        Dragon created = dragonService.createDragon(dragon);
        return Response.status(Response.Status.CREATED)
                .entity(ApiResponse.success(created))
                .build();
    }

    @PUT
    @Path("/{id}")
    public Response updateDragon(@PathParam("id") Long id, Dragon dragon) {
        dragon.setId(id);
        Dragon updated = dragonService.updateDragon(id, dragon);
        return Response.ok(ApiResponse.success(updated)).build();
    }

    @DELETE
    @Path("/{id}")
    public Response deleteDragon(@PathParam("id") Long id) {
        dragonService.deleteDragon(id);
        return Response.noContent().build();
    }

    @GET
    @Path("/name/{name}")
    public Response findDragonsByName(@PathParam("name") String name) {
        List<Dragon> dragons = dragonService.findDragonsByNameContaining(name);
        return Response.ok(ApiResponse.success(dragons)).build();
    }
}
