package si.skupina7.persistence.jpa;

import java.time.OffsetDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import si.skupina7.persistence.model.User;

@Entity
@Table(name = "users")
public class UserEntity {

    @Id
    String id;

    @Column(name = "email")
    String email;

    @Column(name = "name")
    String name;

    @Column(name = "created_at")
    OffsetDateTime createdAt;

    //from record to entity so that it can be inserted into db
    static UserEntity fromUser(User user) {
        UserEntity entity = new UserEntity();
        entity.id = user.id();
        entity.email = user.email();
        entity.name = user.name();
        entity.createdAt = OffsetDateTime.now();
        return entity;
    }

    //entity to record
    User toUser() {
        return new User(id, email, name);
    }
}
