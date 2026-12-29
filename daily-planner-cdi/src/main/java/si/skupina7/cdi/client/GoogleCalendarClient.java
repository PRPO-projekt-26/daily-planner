package si.skupina7.cdi.client;

import io.quarkus.oidc.token.propagation.common.AccessToken;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.QueryParam;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@RegisterRestClient(configKey = "google-calendar")
@AccessToken
@Path("/calendar/v3/calendars/primary/events")
public interface GoogleCalendarClient {

    @GET
    GoogleEventsResponse events(@QueryParam("timeMin") String timeMin,
                                @QueryParam("timeMax") String timeMax,
                                @QueryParam("singleEvents") boolean singleEvents,
                                @QueryParam("orderBy") String orderBy,
                                @QueryParam("maxResults") int maxResults,
                                @QueryParam("pageToken") String pageToken);


}
