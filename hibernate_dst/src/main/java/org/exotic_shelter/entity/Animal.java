package org.exotic_shelter.entity;

import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "animal")
public class Animal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "biological_species", nullable = false, length = 50)
    private String biologicalSpecies;

    @Column(nullable = false)
    private short age;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "disease_id")
    private HealthFeature disease;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aviary_id")
    private Aviary aviary;

    protected Animal() {}

    public Animal(String biologicalSpecies, short age, HealthFeature disease, Aviary aviary) {
        this.biologicalSpecies = biologicalSpecies;
        this.age = age;
        this.disease = disease;
        this.aviary = aviary;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getBiologicalSpecies() {
        return biologicalSpecies;
    }

    public void setBiologicalSpecies(String biologicalSpecies) {
        this.biologicalSpecies = biologicalSpecies;
    }

    public short getAge() {
        return age;
    }

    public void setAge(short age) {
        this.age = age;
    }

    public HealthFeature getDisease() {
        return disease;
    }

    public void setDisease(HealthFeature disease) {
        this.disease = disease;
    }

    public Aviary getAviary() {
        return aviary;
    }

    public void setAviary(Aviary aviary) {
        this.aviary = aviary;
    }
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Animal a)) return false;
        return Objects.equals(id, a.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return String.format("Animal{id=%d, species='%s', age=%d, disease=%s, aviary=%s}",
                id, biologicalSpecies, age,
                disease != null ? disease.getId().toString() : "?",
                aviary != null ? aviary.getId().toString() : "?");
    }
}
