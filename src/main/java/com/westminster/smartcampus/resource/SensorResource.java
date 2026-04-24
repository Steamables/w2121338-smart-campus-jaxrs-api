package com.westminster.smartcampus.resource;

import com.westminster.smartcampus.exception.LinkedResourceNotFoundException;
import com.westminster.smartcampus.model.Sensor;
import com.westminster.smartcampus.store.CampusStore;
import java.util.ArrayList;
import java.util.List;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Path("/sensors")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorResource {
    @GET
    public List<Sensor> getSensors(@QueryParam("type") String type) {
        List<Sensor> sensors = new ArrayList<Sensor>();

        if (type == null || type.trim().isEmpty()) {
            sensors.addAll(CampusStore.SENSORS.values());
            return sensors;
        }

        for (Sensor sensor : CampusStore.SENSORS.values()) {
            if (sensor.getType() != null && sensor.getType().equalsIgnoreCase(type.trim())) {
                sensors.add(sensor);
            }
        }

        return sensors;
    }

    @POST
    public Response createSensor(Sensor sensor) {
        if (sensor == null || isBlank(sensor.getId()) || isBlank(sensor.getType())
                || isBlank(sensor.getStatus()) || isBlank(sensor.getRoomId())) {
            throw new WebApplicationException(
                    "Sensor id, type, status, and roomId are required.",
                    Response.Status.BAD_REQUEST);
        }

        if (CampusStore.SENSORS.containsKey(sensor.getId())) {
            throw new WebApplicationException(
                    "Sensor with id " + sensor.getId() + " already exists.",
                    Response.Status.CONFLICT);
        }

        if (!CampusStore.ROOMS.containsKey(sensor.getRoomId())) {
            throw new LinkedResourceNotFoundException(
                    "Room " + sensor.getRoomId() + " was not found for sensor linkage.");
        }

        CampusStore.SENSORS.put(sensor.getId(), sensor);
        CampusStore.ROOMS.get(sensor.getRoomId()).getSensorIds().add(sensor.getId());

        return Response.status(Response.Status.CREATED).entity(sensor).build();
    }

    @Path("/{sensorId}/readings")
    public SensorReadingResource getReadingResource(@PathParam("sensorId") String sensorId) {
        return new SensorReadingResource(sensorId);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
