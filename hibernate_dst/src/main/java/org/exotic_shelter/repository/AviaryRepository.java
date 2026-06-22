package org.exotic_shelter.repository;

import jakarta.persistence.EntityManager;
import org.exotic_shelter.entity.Aviary;
import org.exotic_shelter.util.HibernateUtil;

import java.util.List;

public class AviaryRepository extends GenericRepository<Aviary, Integer> {

    public AviaryRepository() { super(Aviary.class); }

    public List<Aviary> findByName(String name) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "FROM Aviary a WHERE a.name = :name ORDER BY a.id",
                            Aviary.class)
                    .setParameter("name", name)
                    .getResultList();
        }
    }

    public List<Aviary> findByMicroclimateId(Integer microclimateId) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "FROM Aviary a WHERE a.microclimate.id = :mcId ORDER BY a.id",
                            Aviary.class)
                    .setParameter("mcId", microclimateId)
                    .getResultList();
        }
    }
}
