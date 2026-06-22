package org.exotic_shelter.service;

import org.exotic_shelter.entity.Animal;
import org.exotic_shelter.entity.Aviary;
import org.exotic_shelter.entity.HealthFeature;
import org.exotic_shelter.repository.AnimalRepository;
import org.exotic_shelter.repository.AviaryRepository;
import org.exotic_shelter.repository.HealthFeatureRepository;

import java.time.OffsetDateTime;
import java.util.List;

public class AnimalService {

    private final AnimalRepository animalRepo = new AnimalRepository();
    private final HealthFeatureRepository healthRepo = new HealthFeatureRepository();
    private final AviaryRepository aviaryRepo = new AviaryRepository();

    public List<Animal> getAll() { return animalRepo.findAll(); }

    public Animal getById(Integer id) {
        if (id == null) throw new IllegalArgumentException("ID животного не может быть null");
        return animalRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Животное с id=" + id + " не найдено"));
    }

    public List<Animal> getBySpecies(String species) {
        if (species == null || species.isBlank()) throw new IllegalArgumentException("Вид не может быть пустым");
        return animalRepo.findBySpecies(species);
    }

    public List<Animal> getByAgeGreaterThan(short minAge) {
        if (minAge <= 0) throw new IllegalArgumentException("Возраст должен быть положительным");
        return animalRepo.findByAgeGreaterThan(minAge);
    }

    public List<Animal> getByDisease(HealthFeature disease) {
        if (disease != null && disease.getId() == null) throw new IllegalArgumentException("Болезнь должна иметь id");
        return animalRepo.findByDisease(disease);
    }

    public List<Animal> getByAviary(Aviary aviary) {
        if (aviary != null && aviary.getId() == null) throw new IllegalArgumentException("Вольер должен иметь id");
        return animalRepo.findByAviary(aviary);
    }

    public Animal create(Animal animal) {
        validate(animal);
        checkExternalKeys(animal);
        return animalRepo.save(animal);
    }

    public int createBatch(List<Animal> animals) {
        if (animals == null || animals.isEmpty()) throw new IllegalArgumentException("Список животных пуст");
        for (Animal a : animals) {
            validate(a);
            checkExternalKeys(a);
        }
        return animalRepo.saveAll(animals);
    }

    public Animal update(Animal animal) {
        if (animal.getId() == null) throw new IllegalArgumentException("ID животного обязательно для обновления");
        getById(animal.getId());
        validate(animal);
        checkExternalKeys(animal);
        return animalRepo.update(animal);
    }

    public boolean delete(Integer id) {
        if (id == null) throw new IllegalArgumentException("ID не может быть null");
        return animalRepo.deleteById(id);
    }

    public Animal moveToAviary(Integer animalId, Aviary newAviary) {
        if (animalId == null) throw new IllegalArgumentException("ID животного не может быть null");
        Animal animal = getById(animalId);
        if (newAviary != null) {
            aviaryRepo.findById(newAviary.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Вольер с id=" + newAviary.getId() + " не найден"));
        }
        return animalRepo.moveToAviary(animalId, newAviary)
                .orElseThrow(() -> new RuntimeException("Не удалось переместить животное"));
    }

    public List<Object[]> getTop5MostInspected() {
        return animalRepo.top5MostInspectedAnimals();
    }

    public List<Object[]> getAnimalsWithLastInspection() {
        return animalRepo.findAnimalsWithLastInspection();
    }

    public List<Animal> getAnimalsNotInspectedSince(int days) {
        if (days <= 0) throw new IllegalArgumentException("Количество дней должно быть положительным");
        OffsetDateTime threshold = OffsetDateTime.now().minusDays(days);
        return animalRepo.findAnimalsNotInspectedSince(threshold);
    }

    private void validate(Animal animal) {
        if (animal.getBiologicalSpecies() == null || animal.getBiologicalSpecies().isBlank())
            throw new IllegalArgumentException("Биологический вид обязателен");
        if (animal.getAge() <= 0) throw new IllegalArgumentException("Возраст должен быть положительным");
    }

    private void checkExternalKeys(Animal animal) {
        if (animal.getDisease() != null) {
            healthRepo.findById(animal.getDisease().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Особенность здоровья не найдена"));
        }
        if (animal.getAviary() != null) {
            aviaryRepo.findById(animal.getAviary().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Вольер не найден"));
        }
    }
}
