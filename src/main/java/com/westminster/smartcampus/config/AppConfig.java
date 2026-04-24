package com.westminster.smartcampus.config;

import com.westminster.smartcampus.filter.ApiLoggingFilter;
import com.westminster.smartcampus.mapper.GlobalExceptionMapper;
import com.westminster.smartcampus.mapper.LinkedResourceNotFoundExceptionMapper;
import com.westminster.smartcampus.mapper.RoomNotEmptyExceptionMapper;
import com.westminster.smartcampus.mapper.SensorUnavailableExceptionMapper;
import com.westminster.smartcampus.resource.DiscoveryResource;
import com.westminster.smartcampus.resource.RoomResource;
import com.westminster.smartcampus.resource.SensorResource;
import java.util.HashSet;
import java.util.Set;
import javax.ws.rs.ApplicationPath;
import javax.ws.rs.core.Application;
import org.glassfish.jersey.jackson.JacksonFeature;

@ApplicationPath("/api/v1")
public class AppConfig extends Application {
    @Override
    public Set<Class<?>> getClasses() {
        Set<Class<?>> classes = new HashSet<>();
        classes.add(DiscoveryResource.class);
        classes.add(RoomResource.class);
        classes.add(SensorResource.class);
        classes.add(RoomNotEmptyExceptionMapper.class);
        classes.add(LinkedResourceNotFoundExceptionMapper.class);
        classes.add(SensorUnavailableExceptionMapper.class);
        classes.add(GlobalExceptionMapper.class);
        classes.add(ApiLoggingFilter.class);
        classes.add(JacksonFeature.class);
        return classes;
    }
}
