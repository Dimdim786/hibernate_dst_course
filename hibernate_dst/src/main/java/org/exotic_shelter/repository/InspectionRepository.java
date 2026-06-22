package org.exotic_shelter.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.exotic_shelter.entity.Animal;
import org.exotic_shelter.entity.Inspection;
import org.exotic_shelter.entity.Staff;
import org.exotic_shelter.util.HibernateUtil;

import java.time.OffsetDateTime;
import java.util.List;

public class InspectionRepository extends GenericRepository<Inspection, Integer> {

    public InspectionRepository() { super(Inspection.class); }

    public List<Inspection> findByEmployee(Staff employee) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "FROM Inspection i WHERE i.employee = :employee ORDER BY i.date",
                            Inspection.class)
                    .setParameter("employee", employee)
                    .getResultList();
        }
    }

    public List<Inspection> findByPatient(Animal patient) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "FROM Inspection i WHERE i.patient = :patient ORDER BY i.date",
                            Inspection.class)
                    .setParameter("patient", patient)
                    .getResultList();
        }
    }

    public List<Inspection> findByDate(OffsetDateTime date) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "FROM Inspection i WHERE i.date = :date ORDER BY i.id",
                            Inspection.class)
                    .setParameter("date", date)
                    .getResultList();
        }
    }

    public List<Object[]> getStaffInspectionCount(OffsetDateTime from, OffsetDateTime to) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "SELECT s, COUNT(i.id) " +
                                    "FROM Staff s LEFT JOIN Inspection i ON i.employee = s " +
                                    "   AND i.date BETWEEN :from AND :to " +
                                    "GROUP BY s " +
                                    "ORDER BY COUNT(i.id) DESC", Object[].class)
                    .setParameter("from", from)
                    .setParameter("to", to)
                    .getResultList();
        }
    }

    public int saveAll(List<Inspection> inspections) {
        EntityManager em = HibernateUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            for (int i = 0; i < inspections.size(); i++) {
                em.persist(inspections.get(i));
                if (i > 0 && i % 25 == 0) { em.flush(); em.clear(); }
            }
            tx.commit();
            return inspections.size();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }
}
