package si.skupina7.cdi.client;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.QueryParam;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

/*
@RegisterRestClient - it tells quarkus to generate a HTTP client from this interface and make it injectable.
configKey - it links the interface to its settings in application.properties
 */
@RegisterRestClient(configKey = "open-meteo-geocoding")
@Path("/v1/search")
public interface GeocodingClient {
    @GET
    GeocodingResponse search(@QueryParam("name") String name,
                             @QueryParam("count") int count);
}
