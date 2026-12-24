package si.skupina7.api;

import java.io.IOException;

import io.smallrye.common.annotation.Blocking;
import jakarta.inject.Inject;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.ext.Provider;
import si.skupina7.cdi.UserService;

/*
 Runs before every endpoint. If the request is signed in, make sure the user exists in our database
 (first login creates the row, later logins refresh email and name). Endpoints can then rely on
 the user existing, e.g. for the foreign key from reminder.user_id.

 Anonymous requests (weather, Swagger, ...) are skipped.
 The function (filter) runs on the same thread as the endpoint, which is a worker thread 
 because our resource methods return async (non-reactive) types and is therefore blocking by default.
 */
@Provider
public class UserProvisioningFilter implements ContainerRequestFilter {

    @Inject
    CurrentUser currentUser;

    @Inject
    UserService userService;

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        if (!currentUser.isAuthenticated()) {
            return;
        }
        userService.registerLogin(currentUser.id(), currentUser.email(), currentUser.name());
    }
}
