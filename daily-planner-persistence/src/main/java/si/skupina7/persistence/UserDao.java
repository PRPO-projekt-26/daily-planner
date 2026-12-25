package si.skupina7.persistence;

import java.util.List;
import java.util.Optional;

import si.skupina7.persistence.model.User;

public interface UserDao {

    // creates the user if the id is new, otherwise refreshes email and name
    User upsert(User user);

    Optional<User> findById(String id);

    List<User> findAll();
}
