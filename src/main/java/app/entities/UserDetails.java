
package app.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Entity
public class UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private LocalDate birthDate;

    private Integer startWeight;

    private Integer weight;

    private Integer height;

    private String gender;

    private Integer goalWeight;

    private Integer dailyCalorieGoal;

    private Integer dailyProteinGoal;

    @OneToOne
    @JoinColumn(name = "user_id", unique = true)
    @ToString.Exclude
    private User user;
}
