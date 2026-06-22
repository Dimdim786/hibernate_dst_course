package org.exotic_shelter.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.exotic_shelter.entity.Animal;
import org.exotic_shelter.entity.Aviary;
import org.exotic_shelter.entity.HealthFeature;
import org.exotic_shelter.util.HibernateUtil;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public class AnimalRepository extends GenericRepository<Animal, Integer>{

    public AnimalRepository() { super(Animal.class); }

    public List<Animal> findBySpecies(String species) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "FROM Animal a WHERE a.biologicalSpecies = :species ORDER BY a.id",
                            Animal.class)
                    .setParameter("species", species)
                    .getResultList();
        }
    }

    public List<Animal> findByAgeGreaterThan(short minAge) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "FROM Animal a WHERE a.age > :minAge ORDER BY a.age",
                            Animal.class)
                    .setParameter("minAge", minAge)
                    .getResultList();
        }
    }

    public List<Animal> findByDisease(HealthFeature disease) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            if (disease == null) {
                return em.createQuery(
                        "FROM Animal a WHERE a.disease IS NULL ORDER BY a.id",
                        Animal.class).getResultList();
            } else {
                return em.createQuery(
                                "FROM Animal a WHERE a.disease = :disease ORDER BY a.id",
                                Animal.class)
                        .setParameter("disease", disease)
                        .getResultList();
            }
        }
    }

    public List<Animal> findByAviary(Aviary aviary) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            if (aviary == null) {
                return em.createQuery(
                        "FROM Animal a WHERE a.aviary IS NULL ORDER BY a.id",
                        Animal.class).getResultList();
            } else {
                return em.createQuery(
                                "FROM Animal a WHERE a.aviary = :aviary ORDER BY a.id",
                                Animal.class)
                        .setParameter("aviary", aviary)
                        .getResultList();
            }
        }
    }

    public List<Animal> findAnimalsNotInspectedSince(OffsetDateTime threshold) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "FROM Animal a WHERE NOT EXISTS (" +
                                    "   SELECT 1 FROM Inspection i WHERE i.patient = a " +
                                    "   AND i.date > :threshold )" +
                                    " ORDER BY a.id", Animal.class)
                    .setParameter("threshold", threshold)
                    .getResultList();
        }
    }

    public List<Object[]> top5MostInspectedAnimals() {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "SELECT a, COUNT(i.id) AS cnt " +
                                    "FROM Animal a LEFT JOIN Inspection i ON i.patient = a " +
                                    "GROUP BY a " +
                                    "ORDER BY cnt DESC", Object[].class)
                    .setMaxResults(5)
                    .getResultList();
        }
    }

    public List<Object[]> findAnimalsWithLastInspection() {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "SELECT a, (SELECT MAX(i.date) FROM Inspection i WHERE i.patient = a) " +
                                    "FROM Animal a " +
                                    "ORDER BY (SELECT MAX(i.date) FROM Inspection i WHERE i.patient = a) DESC NULLS LAST",
                            Object[].class)
                    .getResultList();
        }
    }

    public Optional<Animal> moveToAviary(Integer animalId, Aviary newAviary) {
        EntityManager em = HibernateUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Animal animal = em.find(Animal.class, animalId);
            if (animal != null) {
                animal.setAviary(newAviary);
                em.merge(animal);
                tx.commit();
                return Optional.of(animal);
            }
            tx.rollback();
            return Optional.empty();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public int saveAll(List<Animal> animals) {
        EntityManager em = HibernateUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            for (int i = 0; i < animals.size(); i++) {
                em.persist(animals.get(i));
                if (i > 0 && i % 25 == 0) { em.flush(); em.clear(); }
            }
            tx.commit();
            return animals.size();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }
}
