package org.exotic_shelter.service;

import org.exotic_shelter.entity.Staff;
import org.exotic_shelter.repository.StaffRepository;

import java.util.List;
import java.util.Optional;

public class StaffService {

    private final StaffRepository repo = new StaffRepository();

    public List<Staff> getAll() {
        return repo.findAll();
    }

    public Staff getById(Integer id) {
        if (id == null) throw new IllegalArgumentException("ID сотрудника не может быть null");
        return repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Сотрудник с id=" + id + " не найден"));
    }

    public List<Staff> findByName(String firstName, String lastName) {
        if (firstName == null || firstName.isBlank() || lastName == null || lastName.isBlank())
            throw new IllegalArgumentException("Имя и фамилия обязательны");
        return repo.findByFirstNameAndLastName(firstName, lastName);
    }

    public List<Staff> findBySpecialization(String specialization) {
        if (specialization == null || specialization.isBlank())
            throw new IllegalArgumentException("Специализация обязательна");
        return repo.findBySpecialization(specialization);
    }

    public Optional<Staff> findByPhone(String phone) {
        if (phone == null || phone.isBlank()) return Optional.empty();
        return repo.findByPhone(phone);
    }

    public Optional<Staff> findByEmail(String email) {
        if (email == null || email.isBlank()) return Optional.empty();
        return repo.findByEmail(email);
    }

    public Staff create(Staff staff) {
        validate(staff);
        if (staff.getPhone() != null && repo.findByPhone(staff.getPhone()).isPresent())
            throw new IllegalArgumentException("Телефон уже используется");
        if (staff.getEmail() != null && repo.findByEmail(staff.getEmail()).isPresent())
            throw new IllegalArgumentException("Email уже используется");
        return repo.save(staff);
    }

    public Staff update(Staff staff) {
        if (staff.getId() == null) throw new IllegalArgumentException("ID обязателен для обновления");
        Staff existing = getById(staff.getId());
        validate(staff);
        if (staff.getPhone() != null) {
            Optional<Staff> other = repo.findByPhone(staff.getPhone());
            if (other.isPresent() && !other.get().getId().equals(staff.getId()))
                throw new IllegalArgumentException("Телефон уже используется другим сотрудником");
        }
        if (staff.getEmail() != null) {
            Optional<Staff> other = repo.findByEmail(staff.getEmail());
            if (other.isPresent() && !other.get().getId().equals(staff.getId()))
                throw new IllegalArgumentException("Email уже используется другим сотрудником");
        }
        return repo.update(staff);
    }

    public boolean delete(Integer id) {
        if (id == null) throw new IllegalArgumentException("ID не может быть null");
        return repo.deleteById(id);
    }

    private void validate(Staff staff) {
        if (staff.getFirstName() == null || staff.getFirstName().isBlank())
            throw new IllegalArgumentException("Имя обязательно");
        if (staff.getLastName() == null || staff.getLastName().isBlank())
            throw new IllegalArgumentException("Фамилия обязательна");
        if (staff.getSpecialization() == null || staff.getSpecialization().isBlank())
            throw new IllegalArgumentException("Специализация обязательна");
        if (staff.getPost() == null || staff.getPost().isBlank())
            throw new IllegalArgumentException("Должность обязательна");
        if (staff.getPhone() != null && staff.getPhone().isBlank())
            throw new IllegalArgumentException("Телефон не может быть пустым");
        if (staff.getEmail() != null && staff.getEmail().isBlank())
            throw new IllegalArgumentException("Email не может быть пустым");
    }
}
