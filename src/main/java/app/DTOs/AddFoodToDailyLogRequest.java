package app.DTOs;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddFoodToDailyLogRequest {
    private String mealName;
    private Integer foodId;
    private int gram;
}
