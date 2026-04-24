package com.westminster.smartcampus.resource;

import com.westminster.smartcampus.exception.SensorUnavailableException;
import com.westminster.smartcampus.model.Sensor;
import com.westminster.smartcampus.model.SensorReading;
import com.westminster.smartcampus.store.CampusStore;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.POST;
import javax.ws.rs.Produces;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorReadingResource {
    private String sensorId;

    public SensorReadingResource() {
    }

    public SensorReadingResource(String sensorId) {
        this.sensorId = sensorId;
    }

    @GET
    public List<SensorReading> getReadings() {
        Sensor sensor = CampusStore.SENSORS.get(sensorId);

        if (sensor == null) {
            throw new NotFoundException("Sensor " + sensorId + " was not found.");
        }

        List<SensorReading> sensorReadings = CampusStore.READINGS.get(sensorId);
        if (sensorReadings == null) {
            return new ArrayList<SensorReading>();
        }

        return new ArrayList<SensorReading>(sensorReadings);
    }

    @POST
    public Response createReading(SensorReading reading) {
        if (reading == null) {
            throw new WebApplicationException("Reading body is required.", Response.Status.BAD_REQUEST);
        }

        Sensor sensor = CampusStore.SENSORS.get(sensorId);

        if (sensor == null) {
            throw new NotFoundException("Sensor " + sensorId + " was not found.");
        }

        if ("MAINTENANCE".equalsIgnoreCase(sensor.getStatus())) {
            throw new SensorUnavailableException(
                    "Sensor " + sensorId + " is in MAINTENANCE and cannot accept new readings.");
        }

        if (reading.getId() == null || reading.getId().trim().isEmpty()) {
            reading.setId(UUID.randomUUID().toString());
        }

        if (reading.getTimestamp() <= 0) {
            reading.setTimestamp(System.currentTimeMillis());
        }

        List<SensorReading> sensorReadings = CampusStore.READINGS.get(sensorId);
        if (sensorReadings == null) {
            sensorReadings = new ArrayList<SensorReading>();
            CampusStore.READINGS.put(sensorId, sensorReadings);
        }

        sensorReadings.add(reading);
        sensor.setCurrentValue(reading.getValue());

        return Response.status(Response.Status.CREATED).entity(reading).build();
    }
}
