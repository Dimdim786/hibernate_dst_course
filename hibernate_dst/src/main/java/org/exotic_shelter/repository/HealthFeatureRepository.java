package org.exotic_shelter.repository;

import jakarta.persistence.EntityManager;
import org.exotic_shelter.entity.HealthFeature;
import org.exotic_shelter.util.HibernateUtil;

import java.util.List;
import java.util.Optional;

public class HealthFeatureRepository extends GenericRepository<HealthFeature, Integer> {

    public HealthFeatureRepository() { super(HealthFeature.class); }

    public Optional<HealthFeature> findByName(String name) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            List<HealthFeature> list = em.createQuery(
                            "FROM HealthFeature h WHERE h.name = :name",
                            HealthFeature.class)
                    .setParameter("name", name)
                    .getResultList();
            return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
        }
    }
}
