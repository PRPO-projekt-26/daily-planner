package si.skupina7.cdi;

import java.util.List;

import si.skupina7.persistence.model.User;

public interface UserService {

    // Called when somebody is signed in: creates the user the first time we see them
    // and keeps email and name in sync with Google afterwards.
    User registerLogin(String userId, String email, String name);

    User getUser(String userId);

    // Returns all registered users (used by internal endpoints / notifier)
    List<User> getAllUsers();
}