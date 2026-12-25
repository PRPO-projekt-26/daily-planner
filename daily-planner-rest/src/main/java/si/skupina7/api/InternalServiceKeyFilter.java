package si.skupina7.api;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

/**
 * JAX-RS request filter that protects internal service-to-service endpoints (/internal/*)
 * by validating a shared secret passed in the "X-Service-Key" HTTP header.
 */
@Provider // Automatically registers this filter with Quarkus REST / JAX-RS
@Priority(Priorities.AUTHENTICATION) // Runs early in the request pipeline, before authorization and resource methods
public class InternalServiceKeyFilter implements ContainerRequestFilter {

    // Injects the expected secret key from application.properties (or environment variable)
    @ConfigProperty(name = "planner.service-key")
    String expectedKey;

    @Override
    public void filter(ContainerRequestContext requestContext) {
        // Extract the relative request path (e.g., "/internal/users" or "internal/users")
        String path = requestContext.getUriInfo().getPath();

        // Only enforce the service key on /internal endpoints; let public/user endpoints pass through
        if (!path.startsWith("/internal") && !path.startsWith("internal")) {
            return;
        }

        // Read the service key header sent by the calling microservice (e.g., daily-planner-notifier)
        String providedKey = requestContext.getHeaderString("X-Service-Key");

        // Reject the request immediately with 401 Unauthorized if the header is missing or does not match
        if (providedKey == null || !providedKey.equals(expectedKey)) {
            requestContext.abortWith(
                Response.status(Response.Status.UNAUTHORIZED)
                        .type(MediaType.APPLICATION_JSON)
                        .entity("{\"error\":\"Invalid or missing X-Service-Key\"}")
                        .build()
            );
        }
        // If the key matches, do nothing — the request proceeds to the target resource method
    }
}
