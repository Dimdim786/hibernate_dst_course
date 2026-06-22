package org.exotic_shelter.service;

import org.exotic_shelter.entity.Animal;
import org.exotic_shelter.entity.Diet;
import org.exotic_shelter.entity.Food;
import org.exotic_shelter.repository.AnimalRepository;
import org.exotic_shelter.repository.DietRepository;
import org.exotic_shelter.repository.FoodRepository;

import java.util.List;

public class DietService {

    private final DietRepository dietRepo = new DietRepository();
    private final FoodRepository foodRepo = new FoodRepository();
    private final AnimalRepository animalRepo = new AnimalRepository();

    public List<Diet> getAll() { return dietRepo.findAll(); }

    public Diet getById(Integer id) {
        if (id == null) throw new IllegalArgumentException("ID рациона не может быть null");
        return dietRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Рацион с id=" + id + " не найден"));
    }

    public List<Diet> getByFood(Food food) {
        if (food == null || food.getId() == null) throw new IllegalArgumentException("Корм обязателен и должен иметь id");
        return dietRepo.findByFood(food);
    }

    public List<Diet> getByAnimal(Animal animal) {
        if (animal == null || animal.getId() == null) throw new IllegalArgumentException("Животное обязательно и должно иметь id");
        return dietRepo.findByAnimal(animal);
    }

    public Diet create(Diet diet) {
        validate(diet);
        checkExternalKeys(diet);
        return dietRepo.save(diet);
    }

    public Diet update(Diet diet) {
        if (diet.getId() == null) throw new IllegalArgumentException("ID рациона обязателен для обновления");
        getById(diet.getId());
        validate(diet);
        checkExternalKeys(diet);
        return dietRepo.update(diet);
    }

    public boolean delete(Integer id) {
        if (id == null) throw new IllegalArgumentException("ID не может быть null");
        return dietRepo.deleteById(id);
    }

    private void validate(Diet diet) {
        if (diet.getFood() == null) throw new IllegalArgumentException("Корм обязателен");
        if (diet.getAnimal() == null) throw new IllegalArgumentException("Животное обязательно");
    }

    private void checkExternalKeys(Diet diet) {
        foodRepo.findById(diet.getFood().getId())
                .orElseThrow(() -> new IllegalArgumentException("Корм не найден"));
        animalRepo.findById(diet.getAnimal().getId())
                .orElseThrow(() -> new IllegalArgumentException("Животное не найдено"));
    }
}
