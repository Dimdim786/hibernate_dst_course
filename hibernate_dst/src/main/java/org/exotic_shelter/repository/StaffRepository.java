package org.exotic_shelter.repository;

import jakarta.persistence.EntityManager;
import org.exotic_shelter.entity.Staff;
import org.exotic_shelter.util.HibernateUtil;

import java.util.List;
import java.util.Optional;

public class StaffRepository extends GenericRepository<Staff,Integer> {

    public StaffRepository() { super(Staff.class); }

    public List<Staff> findByFirstNameAndLastName(String firstName, String lastName) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "FROM Staff s WHERE s.firstName = :fn AND s.lastName = :ln",
                            Staff.class)
                    .setParameter("fn", firstName)
                    .setParameter("ln", lastName)
                    .getResultList();
        }
    }

    public List<Staff> findBySpecialization(String specialization) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "FROM Staff s WHERE s.specialization = :spec",
                            Staff.class)
                    .setParameter("spec", specialization)
                    .getResultList();
        }
    }

    public Optional<Staff> findByPhone(String phone) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            List<Staff> list = em.createQuery(
                            "FROM Staff s WHERE s.phone = :phone", Staff.class)
                    .setParameter("phone", phone)
                    .getResultList();
            return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
        }
    }

    public Optional<Staff> findByEmail(String email) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            List<Staff> list = em.createQuery(
                            "FROM Staff s WHERE s.email = :email", Staff.class)
                    .setParameter("email", email)
                    .getResultList();
            return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
        }
    }
}
