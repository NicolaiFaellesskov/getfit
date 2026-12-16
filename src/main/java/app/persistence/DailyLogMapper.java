package app.persistence;

import app.DTOs.DailyLogDTO;
import app.entities.DailyLog;
import app.entities.FoodAmount;

import java.util.stream.Collectors;

public class DailyLogMapper {

    public static DailyLogDTO toDTO(DailyLog dailyLog) {
        if (dailyLog == null) {
            return null;
        }

        double totalCalories = dailyLog.getMeals().stream()
                .flatMap(meal -> meal.getFoodAmounts().stream())
                .mapToDouble(FoodAmount::getCalories)
                .sum();

        return DailyLogDTO.builder()
                .id(dailyLog.getId())
                .createdAt(dailyLog.getCreatedAt())
                .meals(dailyLog.getMeals() == null ? null :
                        dailyLog.getMeals().stream()
                                .map(MealMapper::toDTO)
                                .collect(Collectors.toSet()))
                .totalCalories(totalCalories)
                .build();
    }
}