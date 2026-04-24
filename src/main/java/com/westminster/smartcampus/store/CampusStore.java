package com.westminster.smartcampus.store;

import com.westminster.smartcampus.model.Room;
import com.westminster.smartcampus.model.Sensor;
import com.westminster.smartcampus.model.SensorReading;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class CampusStore {
    public static final Map<String, Room> ROOMS = new HashMap<String, Room>();
    public static final Map<String, Sensor> SENSORS = new HashMap<String, Sensor>();
    public static final Map<String, List<SensorReading>> READINGS = new HashMap<String, List<SensorReading>>();

    private CampusStore() {
    }
}
