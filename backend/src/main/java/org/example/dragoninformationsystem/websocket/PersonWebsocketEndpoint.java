package org.example.dragoninformationsystem.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.inject.Inject;
import jakarta.websocket.*;
import jakarta.websocket.server.ServerEndpoint;
import org.example.dragoninformationsystem.model.dto.PersonDto;
import org.example.dragoninformationsystem.model.dto.WebSocketRequest;
import org.example.dragoninformationsystem.model.dto.WebSocketResponse;
import org.example.dragoninformationsystem.model.entity.Location;
import org.example.dragoninformationsystem.model.entity.Person;
import org.example.dragoninformationsystem.service.LocationService;
import org.example.dragoninformationsystem.service.PersonService;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@ServerEndpoint("/ws/persons")
public class PersonWebsocketEndpoint {
    private static final Set<Session> sessions = Collections.newSetFromMap(new ConcurrentHashMap());
    private static final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    @Inject
    private PersonService personService;
    @Inject
    private LocationService locationService;

    public PersonWebsocketEndpoint() {
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    @OnOpen
    public void onOpen(Session session) {
        sessions.add(session);
        System.out.println("WebSocket connected: " + session.getId());
    }

    @OnClose
    public void onClose(Session session) {
        sessions.remove(session);
        System.out.println("WebSocket disconnected: " + session.getId());
    }

    @OnMessage
    public void onMessage(String message, Session session) {
        try {
            WebSocketRequest request = objectMapper.readValue(message, WebSocketRequest.class);
            System.out.println("got message: " + request.action());
            switch (request.action()) {
                case "GET_ALL_PERSONS":
                    handleGetAllPersons(session, request.requestId());
                    break;
                case "GET_ALL_LOCATIONS":
                    handleGetAllLocations(session, request.requestId());
                    break;
                case "GET_PERSON":
                    handleGetPerson(
                            objectMapper.convertValue(request.data().get("id"), Long.class),
                            session,
                            request.requestId()
                    );
                    break;
                case "CREATE_LOCATION":
                    handleCreateLocation(
                            objectMapper.convertValue(request.data(), Location.class),
                            session,
                            request.requestId()
                    );
                    break;
                case "CREATE_PERSON":
                    handleCreatePerson(
                            objectMapper.convertValue(request.data(), Person.class),
                            session,
                            request.requestId()
                    );
                    break;
                case "CREATE_KILLERS_TEAM":
                    System.out.println("CREATE_KILLERS_TEAM...");
                    List<PersonDto> killers = objectMapper.convertValue(
                            request.data().get("killers"),
                            objectMapper.getTypeFactory().constructCollectionType(List.class, PersonDto.class)
                    );
                    System.out.println("killers: " + killers);
                    handleCreateKillersTeam(killers, session, request.requestId());
                    break;
                case "UPDATE_PERSON":
                    handleUpdatePerson(
                            objectMapper.convertValue(request.data(), Person.class),
                            session,
                            request.requestId()
                    );
                    break;
                case "DELETE_PERSON":
                    handleDeletePerson(
                            objectMapper.convertValue(request.data().get("id"), Long.class),
                            session,
                            request.requestId()
                    );
                    break;
                default:
                    sendError(
                            session,
                            "Unknown action: " + request.action(),
                            request.requestId()
                    );
            }
        } catch (Exception e) {
            sendError(session, "Error processing message: " + e.getMessage(), "mock");
        }

    }

    private void handleCreateKillersTeam(List<PersonDto> killers, Session session, String requestId) {
        boolean wasCreated = personService.createKillersTeam(killers);
        WebSocketResponse response = new WebSocketResponse(
                true,
                "New team",
                wasCreated,
                "RESPONSE",
                requestId
        );
        sendMessage(session, response);
    }

    private void handleGetAllLocations(Session session, String requestId) {
        try {
            List<Location> locations = locationService.getAll();
            WebSocketResponse response = new WebSocketResponse(
                    true,
                    "Person retrieved successfully",
                    locations,
                    "RESPONSE",
                    requestId
            );
            sendMessage(session, response);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void handleGetAllPersons(Session session, String requestId) {
        try {
            List<PersonDto> persons = personService.getAllPersons();
            WebSocketResponse response = new WebSocketResponse(
                    true,
                    "Person retrieved successfully",
                    persons,
                    "RESPONSE",
                    requestId
            );
            sendMessage(session, response);
        } catch (Exception var5) {
            sendError(
                    session,
                    "Error getting dragons: " + var5.getMessage(),
                    requestId
            );
        }

    }

    private void handleGetPerson(Long id, Session session, String requestId) {
        try {
            Person person = personService.getPersonById(id);
            WebSocketResponse response = new WebSocketResponse(
                    true,
                    "Person retrieved successfully",
                    person,
                    "RESPONSE",
                    requestId
            );
            sendMessage(session, response);
        } catch (Exception e) {
            sendError(
                    session,
                    "Error getting Person: " + e.getMessage(),
                    requestId
            );
        }

    }

    private void handleCreateLocation(Location location, Session session, String requestId) {
        try {
            Location created = locationService.create(location);
            WebSocketResponse response = new WebSocketResponse(
                    true,
                    "Person created successfully",
                    created,
                    "RESPONSE",
                    requestId
            );
            broadcastPersonCreated(created, requestId);
            sendMessage(session, response);
        } catch (Exception e) {
            sendError(session, "Error creating Person: " + e.getMessage(), requestId);
        }
    }

    private void handleCreatePerson(Person person, Session session, String requestId) {
        try {
            Person created = personService.createPerson(person);
            WebSocketResponse response = new WebSocketResponse(
                    true,
                    "Person created successfully",
                    created,
                    "RESPONSE",
                    requestId
            );
            broadcastPersonCreated(created, requestId);
            sendMessage(session, response);
        } catch (Exception e) {
            sendError(session, "Error creating Person: " + e.getMessage(), requestId);
        }
    }

    private void handleUpdatePerson(Person person, Session session, String requestId) {
        try {
            if (person.getId() == null) {
                sendError(session, "Person ID is required for update", requestId);
                return;
            }

            Person updatedDragon = personService.updatePerson(person.getId(), person);
            WebSocketResponse response = new WebSocketResponse(
                    true,
                    "Person updated successfully",
                    updatedDragon,
                    "RESPONSE",
                    requestId
            );
            broadcastPersonUpdated(updatedDragon, requestId);
            sendMessage(session, response);
        } catch (Exception e) {
            sendError(session, "Error updating Person: " + e.getMessage(), requestId);
        }

    }

    private void handleDeletePerson(Long id, Session session, String requestId) {
        try {
            Person dragonToDelete = personService.getPersonById(id);
            personService.deletePerson(id);
            WebSocketResponse response = new WebSocketResponse(
                    true,
                    "Person deleted successfully",
                    Map.of("id", id),
                    "RESPONSE",
                    requestId
            );
            broadcastPersonDeleted(dragonToDelete, requestId);
            sendMessage(session, response);
        } catch (Exception e) {
            sendError(session, "Error deleting Person: " + e.getMessage(), requestId);
        }

    }

    private void broadcastPersonUpdated(Person person, String requestId) {
        WebSocketResponse notification = new WebSocketResponse(
                true,
                "Person updated",
                person,
                "NOTIFICATION",
                requestId
        );
        broadcast(notification);
    }

    private void broadcastPersonDeleted(Person person, String requestId) {
        WebSocketResponse notification = new WebSocketResponse(
                true,
                "Person deleted",
                Map.of("id", person.getId(),
                        "name", person.getName()),
                "NOTIFICATION",
                requestId
        );
        broadcast(notification);
    }

    private void sendMessage(Session session, Object message) {
        try {
            String json = objectMapper.writeValueAsString(message);
            session.getBasicRemote().sendText(json);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void sendError(Session session, String errorMessage, String requestId) {
        WebSocketResponse response = new WebSocketResponse(
                false,
                errorMessage,
                "ERROR",
                "ERROR",
                requestId
        );
        sendMessage(session, response);
    }

    private void broadcastPersonCreated(Object person, String requestId) {
        WebSocketResponse notification = new WebSocketResponse(
                true, 
                "New Person created", 
                person, "NOTIFICATION", 
                requestId);
        broadcast(notification);
    }

    private void broadcast(Object message) {
        try {
            String json = objectMapper.writeValueAsString(message);
            Iterator var3 = sessions.iterator();

            while(var3.hasNext()) {
                Session session = (Session)var3.next();
                if (session.isOpen()) {
                    session.getBasicRemote().sendText(json);
                }
            }
        } catch (IOException var5) {
            var5.printStackTrace();
        }

    }

    @OnError
    public void onError(Session session, Throwable error) {
        error.printStackTrace();
    }
}
