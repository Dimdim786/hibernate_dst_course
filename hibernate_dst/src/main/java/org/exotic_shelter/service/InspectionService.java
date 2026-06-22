package org.exotic_shelter.service;

import org.exotic_shelter.entity.Animal;
import org.exotic_shelter.entity.Inspection;
import org.exotic_shelter.entity.Staff;
import org.exotic_shelter.repository.AnimalRepository;
import org.exotic_shelter.repository.InspectionRepository;
import org.exotic_shelter.repository.StaffRepository;

import java.time.OffsetDateTime;
import java.util.List;

public class InspectionService {

    private final InspectionRepository inspectionRepo = new InspectionRepository();
    private final StaffRepository staffRepo = new StaffRepository();
    private final AnimalRepository animalRepo = new AnimalRepository();

    public List<Inspection> getAll() { return inspectionRepo.findAll(); }

    public Inspection getById(Integer id) {
        if (id == null) throw new IllegalArgumentException("ID осмотра не может быть null");
        return inspectionRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Осмотр с id=" + id + " не найден"));
    }

    public List<Inspection> getByEmployee(Staff employee) {
        if (employee == null || employee.getId() == null)
            throw new IllegalArgumentException("Сотрудник обязателен и должен иметь id");
        return inspectionRepo.findByEmployee(employee);
    }

    public List<Inspection> getByPatient(Animal patient) {
        if (patient == null || patient.getId() == null)
            throw new IllegalArgumentException("Животное обязательно и должно иметь id");
        return inspectionRepo.findByPatient(patient);
    }

    public List<Inspection> getByDate(OffsetDateTime date) {
        if (date == null) throw new IllegalArgumentException("Дата не может быть null");
        return inspectionRepo.findByDate(date);
    }

    public Inspection create(Inspection inspection) {
        validate(inspection);
        checkExternalKeys(inspection);
        return inspectionRepo.save(inspection);
    }

    public int createBatch(List<Inspection> inspections) {
        if (inspections == null || inspections.isEmpty())
            throw new IllegalArgumentException("Список осмотров пуст");
        for (Inspection i : inspections) {
            validate(i);
            checkExternalKeys(i);
        }
        return inspectionRepo.saveAll(inspections);
    }

    public Inspection update(Inspection inspection) {
        if (inspection.getId() == null) throw new IllegalArgumentException("ID осмотра обязателен для обновления");
        getById(inspection.getId());
        validate(inspection);
        checkExternalKeys(inspection);
        return inspectionRepo.update(inspection);
    }

    public boolean delete(Integer id) {
        if (id == null) throw new IllegalArgumentException("ID не может быть null");
        return inspectionRepo.deleteById(id);
    }

    public List<Object[]> getStaffInspectionStats(OffsetDateTime from, OffsetDateTime to) {
        if (from == null || to == null) throw new IllegalArgumentException("Даты периода обязательны");
        if (from.isAfter(to)) throw new IllegalArgumentException("Начало периода не может быть позже окончания");
        return inspectionRepo.getStaffInspectionCount(from, to);
    }

    private void validate(Inspection inspection) {
        if (inspection.getDate() == null) throw new IllegalArgumentException("Дата осмотра обязательна");
        if (inspection.getEmployee() == null) throw new IllegalArgumentException("Сотрудник обязателен");
        if (inspection.getPatient() == null) throw new IllegalArgumentException("Животное обязательно");
    }

    private void checkExternalKeys(Inspection inspection) {
        staffRepo.findById(inspection.getEmployee().getId())
                .orElseThrow(() -> new IllegalArgumentException("Сотрудник не найден"));
        animalRepo.findById(inspection.getPatient().getId())
                .orElseThrow(() -> new IllegalArgumentException("Животное не найдено"));
    }
}
