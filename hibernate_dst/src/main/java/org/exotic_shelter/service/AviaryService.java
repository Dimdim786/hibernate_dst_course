package org.exotic_shelter.service;

import org.exotic_shelter.entity.Aviary;
import org.exotic_shelter.repository.AviaryRepository;
import org.exotic_shelter.repository.MicroclimateRepository;

import java.util.List;

public class AviaryService {

    private final AviaryRepository aviaryRepo = new AviaryRepository();
    private final MicroclimateRepository microclimateRepo = new MicroclimateRepository();

    public List<Aviary> getAll() { return aviaryRepo.findAll(); }

    public Aviary getById(Integer id) {
        if (id == null) throw new IllegalArgumentException("ID вольера не может быть null");
        return aviaryRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Вольер с id=" + id + " не найден"));
    }

    public List<Aviary> getByName(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Название не может быть пустым");
        return aviaryRepo.findByName(name);
    }

    public List<Aviary> getByMicroclimateId(Integer microclimateId) {
        if (microclimateId == null) throw new IllegalArgumentException("ID микроклимата не может быть null");
        if (microclimateRepo.findById(microclimateId).isEmpty())
            throw new IllegalArgumentException("Микроклимат с id=" + microclimateId + " не найден");
        return aviaryRepo.findByMicroclimateId(microclimateId);
    }

    public Aviary create(Aviary aviary) {
        validate(aviary);
        checkMicroclimateExists(aviary.getMicroclimate().getId());
        return aviaryRepo.save(aviary);
    }

    public Aviary update(Aviary aviary) {
        if (aviary.getId() == null) throw new IllegalArgumentException("ID вольера обязателен для обновления");
        getById(aviary.getId());
        validate(aviary);
        checkMicroclimateExists(aviary.getMicroclimate().getId());
        return aviaryRepo.update(aviary);
    }

    public boolean delete(Integer id) {
        if (id == null) throw new IllegalArgumentException("ID не может быть null");
        return aviaryRepo.deleteById(id);
    }

    private void validate(Aviary aviary) {
        if (aviary.getName() == null || aviary.getName().isBlank())
            throw new IllegalArgumentException("Название вольера обязательно");
        if (aviary.getMicroclimate() == null)
            throw new IllegalArgumentException("Микроклимат обязателен");
    }

    private void checkMicroclimateExists(Integer microclimateId) {
        if (microclimateId == null) throw new IllegalArgumentException("ID микроклимата не может быть null");
        microclimateRepo.findById(microclimateId)
                .orElseThrow(() -> new IllegalArgumentException("Микроклимат с id=" + microclimateId + " не найден"));
    }
}
