package si.skupina7.api;

import io.quarkus.security.Authenticated;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import si.skupina7.api.model.UserProfile;
import si.skupina7.cdi.UserService;

@ApplicationScoped
@Authenticated
public class UsersResource implements UsersApi {

    private final UserService service;
    private final CurrentUser currentUser;

    @Inject
    UsersResource(UserService service, CurrentUser currentUser) {
        this.service = service;
        this.currentUser = currentUser;
    }

    /**
     * Returns the profile of the signed-in user.
     *
     * @return User retrieved successfully
     * @return User not found
     */
    @Override
    public UserProfile getCurrentUser() {
        si.skupina7.persistence.model.User user = service.getUser(currentUser.id());
        return new UserProfile()
                .id(user.id())
                .email(user.email())
                .name(user.name());
    }
}
