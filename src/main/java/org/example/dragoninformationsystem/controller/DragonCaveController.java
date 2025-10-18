package org.example.dragoninformationsystem.controller;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.example.dragoninformationsystem.dto.ApiResponse;
import org.example.dragoninformationsystem.model.DragonCave;
import org.example.dragoninformationsystem.service.DragonCaveService;

import java.util.List;

@Path("/api/caves")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class DragonCaveController {

    @Inject
    DragonCaveService dragonCaveService;

    @GET
    public Response getAllCaves() {
        List<DragonCave> caves = dragonCaveService.getAllDragonCaves();
        return Response.ok(ApiResponse.success(caves)).build();
    }

    @GET
    @Path("/{id}")
    public Response getCaveById(@PathParam("id") Long id) {
        DragonCave cave = dragonCaveService.getDragonCaveById(id);
        return Response.ok(ApiResponse.success(cave)).build();
    }

    @POST
    public Response createCave(DragonCave cave) {
        DragonCave created = dragonCaveService.createDragonCave(cave);
        return Response.status(Response.Status.CREATED)
                .entity(ApiResponse.success(created))
                .build();
    }

    @PUT
    @Path("/{id}")
    public Response updateCave(@PathParam("id") Long id, DragonCave cave) {
        cave.setId(id);
        DragonCave updated = dragonCaveService.updateDragonCave(id, cave);
        return Response.ok(ApiResponse.success(updated)).build();
    }

    @DELETE
    @Path("/{id}")
    public Response deleteCave(@PathParam("id") Long id) {
        dragonCaveService.deleteDragonCave(id);
        return Response.noContent().build();
    }

    @GET
    @Path("/depth/greater-than/{depth}")
    public Response findCavesDeeperThan(@PathParam("depth") long depth) {
        List<DragonCave> caves = dragonCaveService.findCavesDeeperThan(depth);
        return Response.ok(ApiResponse.success(caves)).build();
    }
}
