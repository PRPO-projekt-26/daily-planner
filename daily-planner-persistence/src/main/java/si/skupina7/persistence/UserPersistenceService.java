package si.skupina7.persistence;

import java.util.List;
import java.util.Optional;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import si.skupina7.persistence.model.User;

@ApplicationScoped
public class UserPersistenceService {

    @Inject
    UserDao dao;

    public User upsert(User user) {
        return dao.upsert(user);
    }

    public Optional<User> findById(String id) {
        return dao.findById(id);
    }

    
    public List<User> findAll() {
        return dao.findAll();
    }

}
