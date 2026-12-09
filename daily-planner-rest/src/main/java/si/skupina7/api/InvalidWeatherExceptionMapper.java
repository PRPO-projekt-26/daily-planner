package si.skupina7.api;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import si.skupina7.cdi.exceptions.InvalidWeatherException;

@Provider
public class InvalidWeatherExceptionMapper implements ExceptionMapper<InvalidWeatherException> {

    @Override
    public Response toResponse(InvalidWeatherException e){
        return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
    }
}
