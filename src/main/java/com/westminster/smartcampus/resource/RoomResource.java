package com.westminster.smartcampus.resource;

import com.westminster.smartcampus.model.Room;
import com.westminster.smartcampus.exception.RoomNotEmptyException;
import com.westminster.smartcampus.store.CampusStore;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;

@Path("/rooms")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RoomResource {
    @GET
    public List<Room> getAllRooms() {
        return new ArrayList<Room>(CampusStore.ROOMS.values());
    }

    @POST
    public Response createRoom(Room room, @Context UriInfo uriInfo) {
        if (room == null || isBlank(room.getId()) || isBlank(room.getName())) {
            throw new WebApplicationException("Room id and name are required.", Response.Status.BAD_REQUEST);
        }

        if (CampusStore.ROOMS.containsKey(room.getId())) {
            throw new WebApplicationException("Room with id " + room.getId() + " already exists.",
                    Response.Status.CONFLICT);
        }

        room.setSensorIds(new ArrayList<>());
        CampusStore.ROOMS.put(room.getId(), room);

        URI location = uriInfo.getAbsolutePathBuilder().path(room.getId()).build();
        return Response.created(location).entity(room).build();
    }

    @GET
    @Path("/{roomId}")
    public Room getRoom(@PathParam("roomId") String roomId) {
        Room room = CampusStore.ROOMS.get(roomId);

        if (room == null) {
            throw new NotFoundException("Room " + roomId + " was not found.");
        }

        return room;
    }

    @DELETE
    @Path("/{roomId}")
    public Response deleteRoom(@PathParam("roomId") String roomId) {
        Room room = CampusStore.ROOMS.get(roomId);

        if (room == null) {
            throw new NotFoundException("Room " + roomId + " was not found.");
        }

        if (room.getSensorIds() != null && !room.getSensorIds().isEmpty()) {
            throw new RoomNotEmptyException("Room " + roomId + " still has assigned sensors.");
        }

        CampusStore.ROOMS.remove(roomId);
        return Response.noContent().build();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
