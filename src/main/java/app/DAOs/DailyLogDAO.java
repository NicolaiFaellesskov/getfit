package app.DAOs;

import app.entities.DailyLog;
import app.exceptions.DatabaseException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import app.entities.Food;
import app.entities.FoodAmount;
import app.entities.Meal;
import app.entities.User;

import java.time.LocalDate;
import java.util.List;

public class DailyLogDAO {
    private static final Logger logger = LoggerFactory.getLogger(DailyLogDAO.class);

    private final EntityManagerFactory emf;

    public DailyLogDAO(EntityManagerFactory emf) {
        this.emf = emf;
    }

    public void save(DailyLog dailyLog) throws DatabaseException {
        EntityManager em = emf.createEntityManager();

        try {
            em.getTransaction().begin();
            em.persist(dailyLog);
            em.getTransaction().commit();
        } catch (RuntimeException e) {
            logger.error("Failed to save DailyLog", e);
            throw new DatabaseException("Error, can't save dailyLog", e.getMessage());
        } finally {
            em.close();
        }
    }

    public DailyLog findById(int id) throws DatabaseException {
        EntityManager em = emf.createEntityManager();

        try {
            DailyLog dailyLog = em.createQuery(
                            "SELECT DISTINCT d FROM DailyLog d " +
                                    "LEFT JOIN FETCH d.meals m " +
                                    "LEFT JOIN FETCH m.foodAmounts fa " +
                                    "LEFT JOIN FETCH fa.food " +
                                    "WHERE d.id = :id",
                            DailyLog.class
                    )
                    .setParameter("id", id)
                    .getResultStream()
                    .findFirst()
                    .orElse(null);
            if (dailyLog == null) {
                throw new DatabaseException("Error, dailyLog does not exist");
            }
            return dailyLog;
        } finally {
            em.close();
        }
    }


    public void update(DailyLog dailyLog) throws DatabaseException {
        EntityManager em = emf.createEntityManager();

        try {
            em.getTransaction().begin();
            em.merge(dailyLog);
            em.getTransaction().commit();
        } catch (PersistenceException e) {
            logger.error("Failed to update DailyLog", e);
            throw new DatabaseException("Error, cannot update", e.getMessage());
        } finally {
            em.close();
        }
    }

    public void delete(int id)throws DatabaseException {
        EntityManager em = emf.createEntityManager();

        try {
            em.getTransaction().begin();

            DailyLog dailyLog = em.find(DailyLog.class, id);
            if (dailyLog == null) {
                throw new DatabaseException("DailyLog does not exist");
            }
            if (dailyLog != null) {
                em.remove(dailyLog);
            }

            em.getTransaction().commit();

        }finally {
            em.close();
        }
    }

    public List<DailyLog> findByUserId(Integer userId)throws DatabaseException {
        EntityManager em = emf.createEntityManager();

        try {
            List<DailyLog> dailyLogs = em.createQuery(
                            "SELECT DISTINCT d FROM DailyLog d " +
                                    "LEFT JOIN FETCH d.meals m " +
                                    "LEFT JOIN FETCH m.foodAmounts fa " +
                                    "LEFT JOIN FETCH fa.food " +
                                    "WHERE d.user.id = :userId",
                            DailyLog.class
                    )
                    .setParameter("userId", userId)
                    .getResultList();
            if (dailyLogs.isEmpty()){
                throw new DatabaseException("Error, user dont have any dailyLogs");
            }
            return dailyLogs;
        } finally {
            em.close();
        }
    }

    public DailyLog findByUserIdAndDate(
            Integer userId,
            LocalDate date
    ) throws DatabaseException {

        EntityManager em = emf.createEntityManager();

        try {
            return em.createQuery(
                            "SELECT DISTINCT d FROM DailyLog d " +
                                    "LEFT JOIN FETCH d.meals m " +
                                    "LEFT JOIN FETCH m.foodAmounts fa " +
                                    "LEFT JOIN FETCH fa.food " +
                                    "WHERE d.user.id = :userId " +
                                    "AND d.createdAt = :date",
                            DailyLog.class
                    )
                    .setParameter("userId", userId)
                    .setParameter("date", date)
                    .getResultStream()
                    .findFirst()
                    .orElse(null);

        } catch (RuntimeException e) {
            logger.error("Failed to find DailyLog by user and date", e);
            throw new DatabaseException(
                    "Error, could not find DailyLog",
                    e.getMessage()
            );
        } finally {
            em.close();
        }
    }

    public void addFoodToDailyLog(
            Integer userId,
            String mealName,
            Integer foodId,
            int gram
    ) throws DatabaseException {

        EntityManager em = emf.createEntityManager();

        try {
            em.getTransaction().begin();

            LocalDate today = LocalDate.now();

            // 1. Find dagens DailyLog
            DailyLog dailyLog = em.createQuery(
                            "SELECT d FROM DailyLog d " +
                                    "WHERE d.user.id = :userId " +
                                    "AND d.createdAt = :date",
                            DailyLog.class
                    )
                    .setParameter("userId", userId)
                    .setParameter("date", today)
                    .getResultStream()
                    .findFirst()
                    .orElse(null);

            // 2. Opret DailyLog, hvis den ikke findes
            if (dailyLog == null) {

                User user = em.getReference(User.class, userId);

                dailyLog = DailyLog.builder()
                        .createdAt(today)
                        .user(user)
                        .build();

                em.persist(dailyLog);
            }

            // 3. Find det valgte Meal
            DailyLog finalDailyLog = dailyLog;

            Meal meal = em.createQuery(
                            "SELECT m FROM Meal m " +
                                    "WHERE m.dailyLog.id = :dailyLogId " +
                                    "AND m.mealName = :mealName",
                            Meal.class
                    )
                    .setParameter("dailyLogId", dailyLog.getId())
                    .setParameter("mealName", mealName)
                    .getResultStream()
                    .findFirst()
                    .orElse(null);

            // 4. Opret Meal, hvis det ikke findes
            if (meal == null) {

                meal = Meal.builder()
                        .mealName(mealName)
                        .build();

                finalDailyLog.addMeal(meal);

                em.persist(meal);
            }

            // 5. Find Food i databasen
            Food food = em.find(Food.class, foodId);

            if (food == null) {
                throw new DatabaseException("Food does not exist");
            }

            // 6. Opret FoodAmount
            FoodAmount foodAmount = FoodAmount.builder()
                    .gram(gram)
                    .food(food)
                    .build();

            meal.addFoodAmount(foodAmount);

            em.persist(foodAmount);

            // 7. Gem alle ændringer
            em.getTransaction().commit();

        } catch (DatabaseException e) {

            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }

            throw e;

        } catch (RuntimeException e) {

            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }

            logger.error("Failed to add food to DailyLog", e);

            throw new DatabaseException(
                    "Could not add food to DailyLog",
                    e.getMessage()
            );

        } finally {
            em.close();
        }
    }




}
