package epaw.lab2.repository;

import java.util.Optional;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.NoResultException;
import epaw.lab2.model.User;

public class UserRepository extends BaseRepository {
	
	private static UserRepository instance;

	private UserRepository() {
		super();
	}

	public static synchronized UserRepository getInstance() {
		if (instance == null) {
			instance = new UserRepository();
		}
		return instance;
	}

	public boolean existsByUsername(String username) {
        return findByName(username).isPresent();
	}
	
	public void save(User user) {
        executeInTransaction(em -> {
            if (user.getId() != null && user.getId() > 0) {
                em.merge(user);
            } else {
                em.persist(user);
            }
        });
	}
	
    public Optional<User> findByName(String name) {
        return execute(em -> {
            try {
                TypedQuery<User> query = em.createQuery("SELECT u FROM User u WHERE u.name = :name", User.class);
                query.setParameter("name", name);
                return Optional.of(query.getSingleResult());
            } catch (NoResultException e) {
                return Optional.empty();
            }
        });
    }
}
