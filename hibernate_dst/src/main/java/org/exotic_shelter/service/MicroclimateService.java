package org.exotic_shelter.service;

import org.exotic_shelter.entity.Microclimate;
import org.exotic_shelter.repository.MicroclimateRepository;

import java.math.BigDecimal;
import java.util.List;

public class MicroclimateService {

    private final MicroclimateRepository repo = new MicroclimateRepository();

    public List<Microclimate> getAll() { return repo.findAll(); }

    public Microclimate getById(Integer id) {
        if (id == null) throw new IllegalArgumentException("ID микроклимата не может быть null");
        return repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Микроклимат с id=" + id + " не найден"));
    }

    public List<Microclimate> getByHumidity(BigDecimal humidity) {
        if (humidity == null) throw new IllegalArgumentException("Влажность не может быть null");
        if (humidity.compareTo(BigDecimal.ZERO) < 0 || humidity.compareTo(new BigDecimal("100")) > 0)
            throw new IllegalArgumentException("Влажность должна быть от 0 до 100");
        return repo.findByHumidity(humidity);
    }

    public List<Microclimate> getByTemperature(BigDecimal temperature) {
        if (temperature == null) throw new IllegalArgumentException("Температура не может быть null");
        if (temperature.compareTo(new BigDecimal("-50")) < 0 || temperature.compareTo(new BigDecimal("50")) > 0)
            throw new IllegalArgumentException("Температура должна быть от -50 до 50");
        return repo.findByTemperature(temperature);
    }

    public Microclimate create(Microclimate mc) {
        validate(mc);
        return repo.save(mc);
    }

    public Microclimate update(Microclimate mc) {
        if (mc.getId() == null) throw new IllegalArgumentException("ID обязателен для обновления");
        getById(mc.getId());
        validate(mc);
        return repo.update(mc);
    }

    public boolean delete(Integer id) {
        if (id == null) throw new IllegalArgumentException("ID не может быть null");
        return repo.deleteById(id);
    }

    private void validate(Microclimate mc) {
        if (mc.getHumidity() == null) throw new IllegalArgumentException("Влажность обязательна");
        if (mc.getTemperature() == null) throw new IllegalArgumentException("Температура обязательна");
        if (mc.getHumidity().compareTo(BigDecimal.ZERO) < 0 || mc.getHumidity().compareTo(new BigDecimal("100")) > 0)
            throw new IllegalArgumentException("Влажность должна быть от 0 до 100");
        if (mc.getTemperature().compareTo(new BigDecimal("-50")) < 0 || mc.getTemperature().compareTo(new BigDecimal("50")) > 0)
            throw new IllegalArgumentException("Температура должна быть от -50 до 50");
    }
}
