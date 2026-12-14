package si.skupina7.cdi.client;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.QueryParam;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

/*
@RegisterRestClient - it tells quarkus to generate a HTTP client from this interface and make it injectable.
configKey - it links the interface to its settings in application.properties
 */
@RegisterRestClient(configKey = "open-meteo-forecast")
@Path("/v1/forecast")
public interface ForecastClient {
    @GET
    ForecastResponse forecast(@QueryParam("latitude") double latitude,
                              @QueryParam("longitude") double longitude,
                              @QueryParam("current") String current,
                              @QueryParam("daily") String daily);
}
