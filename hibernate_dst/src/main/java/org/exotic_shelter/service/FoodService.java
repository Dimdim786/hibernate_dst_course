package org.exotic_shelter.service;

import org.exotic_shelter.entity.Food;
import org.exotic_shelter.repository.FoodRepository;

import java.util.List;
import java.util.Optional;

public class FoodService {

    private final FoodRepository repo = new FoodRepository();

    public List<Food> getAll() { return repo.findAll(); }

    public Food getById(Integer id) {
        if (id == null) throw new IllegalArgumentException("ID корма не может быть null");
        return repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Корм с id=" + id + " не найден"));
    }

    public Optional<Food> getByName(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Название корма не может быть пустым");
        return repo.findByName(name);
    }

    public List<Food> getByProductGroup(String productGroup) {
        if (productGroup == null || productGroup.isBlank())
            throw new IllegalArgumentException("Группа продуктов не может быть пустой");
        return repo.findByProductGroup(productGroup);
    }

    public Food create(Food food) {
        validate(food);
        if (repo.findByName(food.getName()).isPresent())
            throw new IllegalArgumentException("Корм с таким названием уже существует");
        return repo.save(food);
    }

    public Food update(Food food) {
        if (food.getId() == null) throw new IllegalArgumentException("ID обязателен для обновления");
        getById(food.getId());
        validate(food);
        Optional<Food> existing = repo.findByName(food.getName());
        if (existing.isPresent() && !existing.get().getId().equals(food.getId()))
            throw new IllegalArgumentException("Название уже используется другим кормом");
        return repo.update(food);
    }

    public boolean delete(Integer id) {
        if (id == null) throw new IllegalArgumentException("ID не может быть null");
        return repo.deleteById(id);
    }

    private void validate(Food food) {
        if (food.getName() == null || food.getName().isBlank())
            throw new IllegalArgumentException("Название корма обязательно");
        if (food.getProductGroup() == null || food.getProductGroup().isBlank())
            throw new IllegalArgumentException("Группа продукта обязательна");
    }
}
