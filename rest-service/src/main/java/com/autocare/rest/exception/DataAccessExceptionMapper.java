package com.autocare.rest.exception;

import com.autocare.core.dao.DataAccessException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.sql.SQLException;

@Provider
public class DataAccessExceptionMapper implements ExceptionMapper<DataAccessException> {
    @Override
    public Response toResponse(DataAccessException exception) {
        SQLException sqlException = findSqlException(exception);
        if (sqlException != null && sqlException.getErrorCode() == 1062) {
            return Response.status(Response.Status.CONFLICT)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErrorResponse(409, "A vehicle with this registration number already exists"))
                .build();
        }
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
            .type(MediaType.APPLICATION_JSON)
            .entity(new ErrorResponse(500, "A database error occurred"))
            .build();
    }

    private SQLException findSqlException(Throwable exception) {
        for (Throwable cause = exception; cause != null; cause = cause.getCause()) {
            if (cause instanceof SQLException sqlException) {
                return sqlException;
            }
        }
        return null;
    }
}
