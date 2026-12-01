package si.skupina7.api;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import si.skupina7.cdi.exceptions.ReminderNotFoundException;

@Provider
public class ReminderNotFoundExceptionMapper implements ExceptionMapper<ReminderNotFoundException> {
    @Override
    public Response toResponse(ReminderNotFoundException exception) {
        return Response.status(Response.Status.NOT_FOUND)
                .entity(exception.getMessage())
                .build();
    }
}