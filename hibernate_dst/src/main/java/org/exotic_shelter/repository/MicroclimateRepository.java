package org.exotic_shelter.repository;

import jakarta.persistence.EntityManager;
import org.exotic_shelter.entity.Microclimate;
import org.exotic_shelter.util.HibernateUtil;

import java.math.BigDecimal;
import java.util.List;

public class MicroclimateRepository extends GenericRepository<Microclimate, Integer> {

    public MicroclimateRepository() { super(Microclimate.class); }

    public List<Microclimate> findByHumidity(BigDecimal humidity) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "FROM Microclimate m WHERE m.humidity = :hum",
                            Microclimate.class)
                    .setParameter("hum", humidity)
                    .getResultList();
        }
    }

    public List<Microclimate> findByTemperature(BigDecimal temperature) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "FROM Microclimate m WHERE m.temperature = :temp",
                            Microclimate.class)
                    .setParameter("temp", temperature)
                    .getResultList();
        }
    }
}
