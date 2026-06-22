package org.exotic_shelter.repository;

import jakarta.persistence.EntityManager;
import org.exotic_shelter.entity.Animal;
import org.exotic_shelter.entity.Diet;
import org.exotic_shelter.entity.Food;
import org.exotic_shelter.util.HibernateUtil;

import java.util.List;
import java.util.Optional;

public class DietRepository extends GenericRepository<Diet, Integer> {

    public DietRepository() { super(Diet.class); }

    public List<Diet> findByFood(Food food) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "FROM Diet d WHERE d.food = :food ORDER BY d.id",
                            Diet.class)
                    .setParameter("food", food)
                    .getResultList();
        }
    }

    public List<Diet> findByAnimal(Animal animal) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "FROM Diet d WHERE d.animal = :animal ORDER BY d.id",
                            Diet.class)
                    .setParameter("animal", animal)
                    .getResultList();
        }
    }

    public Optional<Diet> findByFoodAndAnimal(Food food, Animal animal) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            List<Diet> list = em.createQuery(
                            "FROM Diet d WHERE d.food = :food AND d.animal = :animal",
                            Diet.class)
                    .setParameter("food", food)
                    .setParameter("animal", animal)
                    .getResultList();
            return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
        }
    }
}
