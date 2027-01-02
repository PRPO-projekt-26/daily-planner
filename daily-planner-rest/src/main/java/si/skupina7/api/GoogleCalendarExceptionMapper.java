package si.skupina7.api;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import si.skupina7.cdi.exceptions.GoogleCalendarException;

@Provider
public class GoogleCalendarExceptionMapper implements ExceptionMapper<GoogleCalendarException> {
    @Override
    public Response toResponse(GoogleCalendarException e) {
        return Response.status(Response.Status.BAD_GATEWAY).entity(e.getMessage()).build();
    }
}