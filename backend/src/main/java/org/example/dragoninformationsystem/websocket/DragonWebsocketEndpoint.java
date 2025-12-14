package org.example.dragoninformationsystem.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.inject.Inject;
import jakarta.websocket.*;
import jakarta.websocket.server.ServerEndpoint;
import lombok.extern.log4j.Log4j2;
import org.example.dragoninformationsystem.dto.*;
import org.example.dragoninformationsystem.model.entity.Coordinates;
import org.example.dragoninformationsystem.model.enums.Color;
import org.example.dragoninformationsystem.service.CoordinatesService;
import org.example.dragoninformationsystem.service.DragonCaveService;
import org.example.dragoninformationsystem.service.DragonHeadService;
import org.example.dragoninformationsystem.service.DragonService;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
@Log4j2
@ServerEndpoint("/ws/dragons")
public class DragonWebsocketEndpoint {
    private static final Set<Session> sessions = Collections.newSetFromMap(new ConcurrentHashMap());
    private static final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    @Inject
    private DragonService dragonService;
    @Inject
    private DragonCaveService dragonCaveService;
    @Inject
    private CoordinatesService coordinatesService;
    @Inject
    private DragonHeadService dragonHeadService;

    public DragonWebsocketEndpoint() {
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    @OnOpen
    public void onOpen(Session session) {
        sessions.add(session);
    }

    @OnClose
    public void onClose(Session session) {
        sessions.remove(session);
    }

    @OnMessage
    public void onMessage(String message, Session session) {
        try {
            WebSocketRequest request = objectMapper.readValue(message, WebSocketRequest.class);
            switch (request.action()) {
                case "GET_ALL_HEADS":
                    handleGetAllHeads(session, request.requestId());
                    break;
                case "GET_ALL_COORDINATES":
                    handleGetAllCoordinates(session, request.requestId());
                    break;
                case "GET_ALL_CAVES":
                    handleGetAllCaves(session, request.requestId());
                    break;
                case "CREATE_COORDINATES":
                    handleCreateCoordinates(
                            objectMapper.convertValue(request.data(), Coordinates.class),
                            session,
                            request.requestId()
                    );
                    break;
                case "GET_ALL_DRAGONS":
                    handleGetAllDragons(session, request.requestId());
                    break;
                case "GET_DRAGON":
                    handleGetDragon(
                            objectMapper.convertValue(request.data().get("id"), Long.class),
                            session,
                            request.requestId()
                    );
                    break;
                case "CREATE_DRAGON":
                    handleCreateDragon(
                            objectMapper.convertValue(request.data(), DragonCreateDTO.class),
                            session,
                            request.requestId()
                    );
                    break;
                case "UPDATE_DRAGON":
                    handleUpdateDragon(
                            objectMapper.readValue(
                                    objectMapper.writeValueAsString(request.data()),
                                    DragonGetDTO.class
                            ),
                            session,
                            request.requestId()
                    );
                    break;
                case "DELETE_DRAGON":
                    handleDeleteDragon(
                            objectMapper.convertValue(request.data().get("id"), Long.class),
                            session,
                            request.requestId()
                    );
                    break;
                case "DELETE_COLOR":
                    handleDeleteDragonsByColor(
                            objectMapper.convertValue(request.data().get("color"), Color.class),
                            session,
                            request.requestId()
                    );
                    break;
                default:
                    sendError(session, "Unknown action: " + request.action(), request.requestId());
            }
        } catch (Exception var6) {
            sendError(
                    session,
                    "Error processing message: " + var6.getMessage(),
                    "mock"
            );
        }

    }

    private void handleGetAllHeads(Session session, String requestId) {
        try {
            List<DragonHeadDto> heads = dragonHeadService.getAllHeads();
            WebSocketResponse response = new WebSocketResponse(
                    true,
                    "heads retrieved successfully",
                    heads,
                    "RESPONSE",
                    requestId
            );
            sendMessage(session, response);
        } catch (Exception var5) {
            sendError(session, "Error getting heads: " + var5.getMessage(), requestId);
        }
    }

    private void handleGetAllCoordinates(Session session, String requestId) {
        try{
            List<CoordinatesDto> coordinates = coordinatesService.getAll();
            WebSocketResponse response = new WebSocketResponse(
                    true,
                    "coordinates retrieved successfully",
                    coordinates,
                    "RESPONSE",
                    requestId
            );
            sendMessage(session, response);
        } catch (Exception var5) {
            sendError(session, "Error getting coordinates: " + var5.getMessage(), requestId);
        }
    }

    private void handleGetAllCaves(Session session, String requestId) {
        try{
            List<DragonCaveDto> caves = dragonCaveService.getAllCaves();
            WebSocketResponse response = new WebSocketResponse(
                    true,
                    "Caves retrieved successfully",
                    caves,
                    "RESPONSE",
                    requestId
            );
            sendMessage(session, response);
        } catch (Exception var5) {
            sendError(session, "Error getting caves: " + var5.getMessage(), requestId);
        }
    }

    private void handleGetAllDragons(Session session, String requestId) {
        try {
            List<DragonGetDTO> persons = dragonService.getAllDragons();
            WebSocketResponse response = new WebSocketResponse(
                    true,
                    "Dragon retrieved successfully",
                    persons,
                    "RESPONSE",
                    requestId
            );
            sendMessage(session, response);
        } catch (Exception var5) {
            sendError(session, "Error getting dragons: " + var5.getMessage(), requestId);
        }

    }

    private void handleDeleteDragonsByColor(Color color, Session session, String requestId) {
        dragonService.deleteDragonsByColor(color);
        WebSocketResponse response = new WebSocketResponse(
                true,
                "Dragons with color " + color + " deleted successfully",
                null,
                "NOTIFICATION",
                requestId);
        broadcast(response);
    }

    private void handleGetDragon(Long id, Session session, String requestId) {
        try {
            DragonGetDTO person = dragonService.getDragonById(id);
            WebSocketResponse response = new WebSocketResponse(true,
                    "Dragon retrieved successfully",
                    person,
                    "RESPONSE",
                    requestId);
            sendMessage(session, response);
        } catch (Exception var6) {
            sendError(session, "Error getting Dragon: " + var6.getMessage(), requestId);
        }

    }

    private void handleCreateCoordinates(Coordinates coordinates, Session session, String requestId) {
        try {
            CoordinatesDto dto = coordinatesService.create(coordinates);
            WebSocketResponse response = new WebSocketResponse(
                    true,
                    "Dragon created successfully",
                    dto,
                    "RESPONSE",
                    requestId
            );
            broadcastDragonCreated(dto, requestId);
            sendMessage(session, response);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void handleCreateDragon(DragonCreateDTO dragon, Session session, String requestId) {
        try {
            DragonGetDTO created = dragonService.createDragon(dragon);
            WebSocketResponse response = new WebSocketResponse(true,
                    "Dragon created successfully",
                    created,
                    "RESPONSE",
                    requestId);
            broadcastDragonCreated(created, requestId);
            sendMessage(session, response);
        } catch (Exception var6) {
            sendError(session, "Error creating Dragon: " + var6.getMessage(), requestId);
        }

    }

    private void handleUpdateDragon(DragonGetDTO dragon, Session session, String requestId) {
        try {
            DragonGetDTO updatedDragon = dragonService.updateDragon(dragon.id(), dragon);
            WebSocketResponse response = new WebSocketResponse(
                    true,
                    "Dragon updated successfully",
                    updatedDragon,
                    "RESPONSE",
                    requestId
            );
            broadcastDragonUpdated(updatedDragon, requestId);
            sendMessage(session, response);
        } catch (Exception var6) {
            sendError(session, "Error updating Dragon: " + var6.getMessage(), requestId);
        }

    }

    private void handleDeleteDragon(Long id, Session session, String requestId) {
        try {
            DragonGetDTO dragonToDelete = dragonService.getDragonById(id);
            dragonService.deleteDragon(id);
            WebSocketResponse response = new WebSocketResponse(
                    true,
                    "Dragon deleted successfully",
                    Map.of("id", id),
                    "RESPONSE",
                    requestId
            );
            broadcast(response);
            broadcastDragonDeleted(dragonToDelete, requestId);
            sendMessage(session, response);
        } catch (Exception var6) {
            sendError(session, "Error deleting Dragon: " + var6.getMessage(), requestId);
        }

    }

    private void broadcastDragonUpdated(DragonGetDTO person, String requestId) {
        WebSocketResponse notification = new WebSocketResponse(
                true,
                "Dragon updated",
                person,
                "NOTIFICATION",
                requestId
        );
        broadcast(notification);
    }

    private void broadcastDragonDeleted(DragonGetDTO person, String requestId) {
        WebSocketResponse notification = new WebSocketResponse(
                true,
                "Dragon deleted",
                Map.of("id", person.id(), "name", person.name()),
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
            throw new RuntimeException(e);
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

    private void broadcastDragonCreated(Object dragon, String requestId) {
        WebSocketResponse notification = new WebSocketResponse(
                true, 
                "New Dragon created", 
                dragon,
                "NOTIFICATION", 
                requestId
        );
        broadcast(notification);
    }

    private void broadcast(Object message) {
        try {
            String json = objectMapper.writeValueAsString(message);
            for (Session session : sessions) {
                if (session.isOpen()) {
                    session.getBasicRemote().sendText(json);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    @OnError
    public void onError(Session session, Throwable error) {
        error.printStackTrace();
    }
}
