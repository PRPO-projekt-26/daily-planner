package si.skupina7.persistence.jpa;

import java.util.Optional;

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
     */
    @Override
    @Transactional
    public User upsert(User user) {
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
}
