package com.autocare.rest;

import com.autocare.rest.exception.ApiExceptionMapper;
import com.autocare.rest.exception.DataAccessExceptionMapper;
import com.autocare.rest.exception.IllegalArgumentExceptionMapper;
import com.autocare.rest.exception.JsonMappingExceptionMapper;
import com.autocare.rest.exception.IllegalStateExceptionMapper;
import com.autocare.rest.exception.UnexpectedExceptionMapper;
import com.autocare.rest.resource.MaintenanceResource;
import com.autocare.rest.resource.VehicleResource;
import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.server.ResourceConfig;

public class RestApplication extends ResourceConfig {
    public RestApplication() {
        register(JacksonFeature.class);
        register(VehicleResource.class);
        register(MaintenanceResource.class);
        register(ApiExceptionMapper.class);
        register(DataAccessExceptionMapper.class);
        register(IllegalArgumentExceptionMapper.class);
        register(JsonMappingExceptionMapper.class);
        register(IllegalStateExceptionMapper.class);
        register(UnexpectedExceptionMapper.class);
    }
}
