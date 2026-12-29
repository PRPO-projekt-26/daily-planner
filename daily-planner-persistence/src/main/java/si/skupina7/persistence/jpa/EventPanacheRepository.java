package si.skupina7.persistence.jpa;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class EventPanacheRepository implements PanacheRepositoryBase<EventEntity, String> {
}
