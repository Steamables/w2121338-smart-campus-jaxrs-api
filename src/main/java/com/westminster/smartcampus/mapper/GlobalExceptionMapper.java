package com.westminster.smartcampus.mapper;

import com.westminster.smartcampus.model.ErrorMessage;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class GlobalExceptionMapper implements ExceptionMapper<Throwable> {
    private static final Logger LOGGER = Logger.getLogger(GlobalExceptionMapper.class.getName());

    @Override
    public Response toResponse(Throwable exception) {
        if (exception instanceof WebApplicationException) {
            WebApplicationException webApplicationException = (WebApplicationException) exception;
            int statusCode = webApplicationException.getResponse().getStatus();
            String message = exception.getMessage();

            if (message == null || message.trim().isEmpty()) {
                Status status = Status.fromStatusCode(statusCode);
                message = status != null ? status.getReasonPhrase() : "HTTP Error";
            }

            ErrorMessage errorMessage = new ErrorMessage(message, statusCode);
            return Response.status(statusCode).entity(errorMessage).build();
        }

        LOGGER.log(Level.SEVERE, "Unhandled server error", exception);
        ErrorMessage errorMessage = new ErrorMessage("An unexpected internal server error occurred.", 500);
        return Response.status(Status.INTERNAL_SERVER_ERROR).entity(errorMessage).build();
    }
}
