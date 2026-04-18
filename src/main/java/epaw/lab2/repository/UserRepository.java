package epaw.lab2.repository;

import java.util.Optional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.TypedQuery;
import epaw.lab2.model.User;
import epaw.lab2.util.JPAUtil;

public class UserRepository {
	
	private static UserRepository instance;
    private EntityManagerFactory emf;

	private UserRepository() {
		this.emf = JPAUtil.getEntityManagerFactory();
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
        EntityManager em = emf.createEntityManager();
		try {
            em.getTransaction().begin();
            if (user.getId() != null && user.getId() > 0) {
                em.merge(user);
            } else {
                em.persist(user);
            }
            em.getTransaction().commit();
		} catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
			e.printStackTrace();
		} finally {
            em.close();
        }
	}
	
    public Optional<User> findByName(String name) {
        EntityManager em = emf.createEntityManager();
        try {
            TypedQuery<User> query = em.createQuery("SELECT u FROM User u WHERE u.name = :name", User.class);
            query.setParameter("name", name);
            User user = query.getSingleResult();
            return Optional.of(user);
        } catch (jakarta.persistence.NoResultException e) {
            return Optional.empty();
        } catch (Exception e) {
            e.printStackTrace();
            return Optional.empty();
        } finally {
            em.close();
        }
    }
}
