
package app.controllers;

import app.DAOs.UserDetailsDAO;
import app.DTOs.UserDetailsDTO;
import app.config.HibernateConfig;
import app.entities.UserDetails;
import io.javalin.http.Context;
import jakarta.persistence.EntityManagerFactory;

public class UserDetailsController {

    private final UserDetailsDAO dao;

    public UserDetailsController() {
        EntityManagerFactory emf =
                HibernateConfig.getEntityManagerFactory();

        this.dao = new UserDetailsDAO(emf);
    }

    // Hent brugerens profil
    public void read(Context ctx) {

        Integer userId = ctx.attribute("userId");

        UserDetails details = dao.findByUserId(userId);

        if (details == null) {
            ctx.status(404).json(
                    java.util.Map.of(
                            "message", "Profile not found"
                    )
            );
            return;
        }

        ctx.status(200).json(toDTO(details));
    }

    // Opret eller opdater brugerens profil
    public void update(Context ctx) {

        Integer userId = ctx.attribute("userId");

        UserDetailsDTO request =
                ctx.bodyAsClass(UserDetailsDTO.class);

        if (request.height() != null && request.height() <= 0) {
            ctx.status(400).json(
                    java.util.Map.of("error", "Invalid height")
            );
            return;
        }

        if (request.weight() != null && request.weight() <= 0) {
            ctx.status(400).json(
                    java.util.Map.of("error", "Invalid weight")
            );
            return;
        }

        if (request.startWeight() != null && request.startWeight() <= 0) {
            ctx.status(400).json(
                    java.util.Map.of("error", "Invalid start weight")
            );
            return;
        }

        UserDetails details = UserDetails.builder()
                .birthDate(request.birthDate())
                .startWeight(request.startWeight())
                .weight(request.weight())
                .height(request.height())
                .gender(request.gender())
                .goalWeight(request.goalWeight())
                .dailyCalorieGoal(request.dailyCalorieGoal())
                .dailyProteinGoal(request.dailyProteinGoal())
                .build();

        UserDetails saved = dao.saveOrUpdate(userId, details);

        ctx.status(200).json(toDTO(saved));
    }

    private UserDetailsDTO toDTO(UserDetails details) {

        return new UserDetailsDTO(
                details.getBirthDate(),
                details.getStartWeight(),
                details.getWeight(),
                details.getHeight(),
                details.getGender(),
                details.getGoalWeight(),
                details.getDailyCalorieGoal(),
                details.getDailyProteinGoal()
        );
    }
}
