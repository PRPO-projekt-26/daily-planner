package si.skupina7.api;


import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import si.skupina7.cdi.exceptions.InvalidCalendarException;

@Provider
public class InvalidCalendarExceptionMapper implements ExceptionMapper<InvalidCalendarException> {

    @Override
    public Response toResponse(InvalidCalendarException e){
        return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
    }


}
