
package app.DAOs;

import app.entities.User;
import app.entities.UserDetails;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

public class UserDetailsDAO {

    private final EntityManagerFactory emf;

    public UserDetailsDAO(EntityManagerFactory emf) {
        this.emf = emf;
    }

    public UserDetails findByUserId(int userId) {
        EntityManager em = emf.createEntityManager();

        try {
            return em.createQuery(
                            "SELECT ud FROM UserDetails ud " +
                                    "WHERE ud.user.id = :userId",
                            UserDetails.class
                    )
                    .setParameter("userId", userId)
                    .getResultStream()
                    .findFirst()
                    .orElse(null);

        } finally {
            em.close();
        }
    }

    public UserDetails saveOrUpdate(
            int userId,
            UserDetails details
    ) {
        EntityManager em = emf.createEntityManager();

        try {
            em.getTransaction().begin();

            UserDetails existing = em.createQuery(
                            "SELECT ud FROM UserDetails ud " +
                                    "WHERE ud.user.id = :userId",
                            UserDetails.class
                    )
                    .setParameter("userId", userId)
                    .getResultStream()
                    .findFirst()
                    .orElse(null);

            if (existing == null) {
                User user = em.find(User.class, userId);

                if (user == null) {
                    throw new RuntimeException("User not found");
                }

                details.setUser(user);
                em.persist(details);

            } else {
                existing.setBirthDate(details.getBirthDate());
                existing.setStartWeight(details.getStartWeight());
                existing.setWeight(details.getWeight());
                existing.setHeight(details.getHeight());
                existing.setGender(details.getGender());
                existing.setGoalWeight(details.getGoalWeight());
                existing.setDailyCalorieGoal(details.getDailyCalorieGoal());
                existing.setDailyProteinGoal(details.getDailyProteinGoal());

                details = existing;
            }

            em.getTransaction().commit();

            return details;

        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;

        } finally {
            em.close();
        }
    }
}
