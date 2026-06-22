package org.exotic_shelter.service;

import org.exotic_shelter.entity.HealthFeature;
import org.exotic_shelter.repository.HealthFeatureRepository;

import java.util.List;
import java.util.Optional;

public class HealthFeatureService {

    private final HealthFeatureRepository repo = new HealthFeatureRepository();

    public List<HealthFeature> getAll() { return repo.findAll(); }

    public HealthFeature getById(Integer id) {
        if (id == null) throw new IllegalArgumentException("ID не может быть null");
        return repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Особенность здоровья с id=" + id + " не найдена"));
    }

    public Optional<HealthFeature> getByName(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Название не может быть пустым");
        return repo.findByName(name);
    }

    public HealthFeature create(HealthFeature hf) {
        validate(hf);
        if (repo.findByName(hf.getName()).isPresent())
            throw new IllegalArgumentException("Особенность с таким названием уже существует");
        return repo.save(hf);
    }

    public HealthFeature update(HealthFeature hf) {
        if (hf.getId() == null) throw new IllegalArgumentException("ID обязателен для обновления");
        getById(hf.getId());
        validate(hf);
        Optional<HealthFeature> existing = repo.findByName(hf.getName());
        if (existing.isPresent() && !existing.get().getId().equals(hf.getId()))
            throw new IllegalArgumentException("Название уже используется другой записью");
        return repo.update(hf);
    }

    public boolean delete(Integer id) {
        if (id == null) throw new IllegalArgumentException("ID не может быть null");
        return repo.deleteById(id);
    }

    private void validate(HealthFeature hf) {
        if (hf.getName() == null || hf.getName().isBlank())
            throw new IllegalArgumentException("Название обязательно");
        if (hf.getDescription() == null || hf.getDescription().isBlank())
            throw new IllegalArgumentException("Описание обязательно");
    }
}
