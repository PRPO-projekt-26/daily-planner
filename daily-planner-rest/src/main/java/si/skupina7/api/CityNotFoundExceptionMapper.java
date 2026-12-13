package si.skupina7.api;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import si.skupina7.cdi.exceptions.CityNotFoundException;

@Provider
public class CityNotFoundExceptionMapper implements ExceptionMapper<CityNotFoundException> {

    @Override
    public Response toResponse(CityNotFoundException e) {
        return Response.status(Response.Status.NOT_FOUND).entity(e.getMessage()).build();
    }
}