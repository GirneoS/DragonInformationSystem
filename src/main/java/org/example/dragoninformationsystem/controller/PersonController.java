package org.example.dragoninformationsystem.controller;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.example.dragoninformationsystem.dto.ApiResponse;
import org.example.dragoninformationsystem.model.Person;
import org.example.dragoninformationsystem.service.PersonService;

import java.util.List;

@Path("/api/persons")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PersonController {

    @Inject
    PersonService personService;

    @GET
    public Response getAllPersons() {
        List<Person> persons = personService.getAllPersons();
        return Response.ok(ApiResponse.success(persons)).build();
    }

    @GET
    @Path("/{id}")
    public Response getPersonById(@PathParam("id") Long id) {
        Person person = personService.getPersonById(id);
        return Response.ok(ApiResponse.success(person)).build();
    }

    @POST
    public Response createPerson(Person person) {
        Person created = personService.createPerson(person);
        return Response.status(Response.Status.CREATED)
                .entity(ApiResponse.success(created))
                .build();
    }

    @PUT
    @Path("/{id}")
    public Response updatePerson(@PathParam("id") Long id, Person person) {
        person.setId(id);
        Person updated = personService.updatePerson(id, person);
        return Response.ok(ApiResponse.success(updated)).build();
    }

    @DELETE
    @Path("/{id}")
    public Response deletePerson(@PathParam("id") Long id) {
        personService.deletePerson(id);
        return Response.noContent().build();
    }

    @GET
    @Path("/name/{name}")
    public Response findPersonsByName(@PathParam("name") String name) {
        List<Person> persons = personService.findByName(name);
        return Response.ok(ApiResponse.success(persons)).build();
    }

    @GET
    @Path("/nationality/{nationality}")
    public Response findPersonsByNationality(@PathParam("nationality") String nationality) {
        List<Person> persons = personService.findByNationality(nationality);
        return Response.ok(ApiResponse.success(persons)).build();
    }
}
