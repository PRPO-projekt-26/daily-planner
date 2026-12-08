package si.skupina7.api;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import si.skupina7.cdi.exceptions.InvalidReminderException;

@Provider 
public class InvalidReminderExceptionMapper implements ExceptionMapper<InvalidReminderException> {

    @Override
    public Response toResponse(InvalidReminderException exception) {
        return Response.status(Response.Status.BAD_REQUEST)
                .entity(exception.getMessage())
                .build();
    }
}