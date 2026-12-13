package si.skupina7.api;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import si.skupina7.cdi.exceptions.WeatherProviderException;

@Provider
public class WeatherProviderExceptionMapper implements ExceptionMapper<WeatherProviderException> {

    @Override
    public Response toResponse(WeatherProviderException e){
        return Response.status(Response.Status.BAD_GATEWAY).entity(e.getMessage()).build();

    }


}
