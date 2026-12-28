package si.skupina7.cdi;

import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import si.skupina7.cdi.exceptions.UserNotFoundException;
import si.skupina7.persistence.UserPersistenceService;
import si.skupina7.persistence.model.User;

@ApplicationScoped
public class UserServiceImpl implements UserService {

    @Inject
    UserPersistenceService persistenceService;

    @Override
    public User registerLogin(String userId, String email, String name) {
        // a signed-in request without an id is a bug in the security setup, not a client error
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("userId must not be empty");
        }
        return persistenceService.upsert(new User(userId, email, name));
    }

    @Override
    public User getUser(String userId) {
        return persistenceService.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
    }

    @Override
    public List<User> getAllUsers() {
        return persistenceService.findAll();
    }
}
