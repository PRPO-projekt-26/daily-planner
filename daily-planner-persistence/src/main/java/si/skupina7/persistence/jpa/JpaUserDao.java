package si.skupina7.persistence.jpa;

import java.util.List;
import java.util.Optional;

import io.quarkus.narayana.jta.QuarkusTransaction;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import si.skupina7.persistence.UserDao;
import si.skupina7.persistence.model.User;

@ApplicationScoped
public class JpaUserDao implements UserDao {

    @Inject
    UserPanacheRepository repo;

    /*
    is called at every authentication request:
    UserProvisioningFilter.filter() -> UserServiceImpl.registerLogin() -> UserPersistenceService.upsert() -> JpaUserDao.upsert()

    upsert - update + insert -> it inserts a new record into the db, if it already exists it updates it
     */
    @Override
    public User upsert(User user) {
        /*
        if a new user sends two requests for sign in at the same time one will return an exception
        this way we one can create a user and the other can try again and get that a user already exists in the db
        */
        try {
            // it tells quarkus to strat a new transation an dcalls it (.call())
            return QuarkusTransaction.requiringNew().call(() -> findOrSave(user));
        } catch (RuntimeException e) {
            // probably another request inserted the same user first: try once more
            return QuarkusTransaction.requiringNew().call(() -> findOrSave(user));
        }

        
    }

    private User findOrSave(User user){
        UserEntity entity = repo.findById(user.id());

        //if the user doesn't exists create a new one
        if (entity == null) {
            entity = UserEntity.fromUser(user);
            repo.persist(entity);
        } else {
            // managed entity: Hibernate only writes to the database if a value really changed
            entity.email = user.email();
            entity.name = user.name();
        }
        return entity.toUser();
    }

    /*
    is called only from the UserSource when user requests /user/me
     */
    @Override
    @Transactional
    public Optional<User> findById(String id) {
        UserEntity entity = repo.findById(id);
        if (entity == null) {
            return Optional.empty();
        }
        return Optional.of(entity.toUser());
    }



    @Override
    @Transactional
    public List<User> findAll() {
        // Fetch all UserEntity rows and map them to domain User records
        return repo.listAll().stream()
                .map(UserEntity::toUser)
                .toList();
}

}
