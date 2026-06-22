package org.exotic_shelter.repository;

import jakarta.persistence.EntityManager;
import org.exotic_shelter.entity.Food;
import org.exotic_shelter.util.HibernateUtil;

import java.util.List;
import java.util.Optional;

public class FoodRepository extends GenericRepository<Food, Integer>{

    public FoodRepository() { super(Food.class); }

    public Optional<Food> findByName(String name) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            List<Food> list = em.createQuery(
                            "FROM Food f WHERE f.name = :name", Food.class)
                    .setParameter("name", name)
                    .getResultList();
            return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
        }
    }

    public List<Food> findByProductGroup(String productGroup) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "FROM Food f WHERE f.productGroup = :group ORDER BY f.name",
                            Food.class)
                    .setParameter("group", productGroup)
                    .getResultList();
        }
    }

}
