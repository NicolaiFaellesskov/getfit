package app.controllers;

import app.DTOs.FoodDTO;
import app.exceptions.DatabaseException;
import app.services.foodService.FoodSearchService;
import io.javalin.http.Context;

import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

import app.config.HibernateConfig;
import app.DAOs.FoodDAO;
import app.entities.Food;
import app.persistence.FoodMapper;
import java.util.Map;

public class FoodController {

    private final FoodSearchService foodSearchService =
            new FoodSearchService();
    private final FoodDAO foodDAO =
            new FoodDAO(HibernateConfig.getEntityManagerFactory());

    public void search(Context ctx) {
        String search = ctx.queryParam("search");

        if (search == null || search.isBlank()) {
            ctx.status(400).result("Missing search parameter");
            return;
        }

        Future<List<FoodDTO>> future =
                foodSearchService.searchFood(search);

        try {
            List<FoodDTO> foods = future.get();

            ctx.status(200);
            ctx.json(foods);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            ctx.status(500).result("Search interrupted");

        } catch (ExecutionException e) {
            ctx.status(500).result("Food search failed");
        }

    }
    public void save(Context ctx) {
        FoodDTO foodDTO = ctx.bodyAsClass(FoodDTO.class);

        if (foodDTO.getName() == null || foodDTO.getName().isBlank()) {
            ctx.status(400).result("Food name is missing");
            return;
        }

        try {
            Food food = foodDAO.findByBarcode(foodDTO.getBarcode());

            if (food == null) {
                food = FoodMapper.toEntity(foodDTO);
                food = foodDAO.save(food);
            }

            ctx.status(201).json(Map.of(
                    "foodId", food.getId()
            ));

        } catch (DatabaseException e) {
            ctx.status(500).result("Could not save food");
        }
    }
}
