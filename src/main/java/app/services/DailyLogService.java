
package app.services;

import app.DAOs.DailyLogDAO;
import app.config.HibernateConfig;
import app.entities.DailyLog;
import app.entities.User;
import app.exceptions.DatabaseException;
import jakarta.persistence.EntityManagerFactory;

import java.time.LocalDate;

public class DailyLogService {

    private final DailyLogDAO dailylogDAO;

    public DailyLogService() {
        EntityManagerFactory emf =
                HibernateConfig.getEntityManagerFactory();

        this.dailylogDAO = new DailyLogDAO(emf);
    }

    public DailyLog getOrCreateToday(Integer userId) throws DatabaseException {

        LocalDate today = LocalDate.now();

        // Find brugerens DailyLog for i dag
        DailyLog dailyLog = dailylogDAO.findByUserIdAndDate(
                userId, today
        );

        // Hvis den ikke findes, opret en ny
        if (dailyLog == null) {

            User user = new User();
            user.setId(userId);

            dailyLog = DailyLog.builder()
                    .createdAt(today)
                    .user(user)
                    .build();

            dailylogDAO.save(dailyLog);
        }

        return dailyLog;
    }
    public void addFood(
            Integer userId,
            String mealName,
            Integer foodId,
            int gram
    ) throws DatabaseException {

        dailylogDAO.addFoodToDailyLog(
                userId,
                mealName,
                foodId,
                gram
        );
    }


}
