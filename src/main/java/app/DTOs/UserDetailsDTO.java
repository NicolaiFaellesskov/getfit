
package app.DTOs;

import java.time.LocalDate;

public record UserDetailsDTO(
        LocalDate birthDate,
        Integer startWeight,
        Integer weight,
        Integer height,
        String gender,
        Integer goalWeight,
        Integer dailyCalorieGoal,
        Integer dailyProteinGoal
) {}
