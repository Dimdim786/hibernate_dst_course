package org.exotic_shelter.entity;

import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "aviary")
public class Aviary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 50)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "microclimate_id", nullable = false)
    private Microclimate microclimate;

    protected Aviary() {}

    public Aviary(String name, Microclimate microclimate) {
        this.name = name;
        this.microclimate = microclimate;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Microclimate getMicroclimate() {
        return microclimate;
    }

    public void setMicroclimate(Microclimate microclimate) {
        this.microclimate = microclimate;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Aviary a)) return false;
        return Objects.equals(id, a.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return String.format("Aviary{id=%d, name='%s', microclimate_id=%d}",
                id, name, microclimate != null ? microclimate.getId() : -1);
    }
}
