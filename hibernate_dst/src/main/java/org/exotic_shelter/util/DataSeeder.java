package org.exotic_shelter.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.exotic_shelter.entity.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

public class DataSeeder {
    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private DataSeeder() {}

    public static void seed() {
        EntityManager em = HibernateUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            Long staffCount = em.createQuery("SELECT COUNT(s) FROM Staff s", Long.class)
                    .getSingleResult();
            if (staffCount > 0) {
                tx.commit();
                log.info("Начальные данные уже присутствуют, заполнение пропущено");
                return;
            }

            List<Microclimate> microclimates = List.of(
                    new Microclimate(new BigDecimal("64.24"), new BigDecimal("5.33")),
                    new Microclimate(new BigDecimal("23.34"), new BigDecimal("27.56")),
                    new Microclimate(new BigDecimal("0.26"), new BigDecimal("29.36")),
                    new Microclimate(new BigDecimal("81.74"), new BigDecimal("25.46")),
                    new Microclimate(new BigDecimal("56.58"), new BigDecimal("24.64"))
            );
            microclimates.forEach(em::persist);
            em.flush();

            List<HealthFeature> healthFeatures = List.of(
                    new HealthFeature("Алопеция", "Cостояние, при котором участки на поверхности тела, обычно покрытые шерстью, содержат участки, на которых шерсть отсутствует"),
                    new HealthFeature("Бешенство", "Природно-очаговое особо опасное смертельное инфекционное заболевание, вызываемое вирусом бешенства (Rabies virus), включённым в род Lyssavirus семейства Rhabdoviridae"),
                    new HealthFeature("Алеутская болезнь норок", "Контагиозная болезнь животных семейства куньих (в частности, хорьков и норок), возникающая вследствие парвовирусной инфекции"),
                    new HealthFeature("Диспепсия молодняка", "Острое расстройство пищеварения в первые 10 дней жизни, характеризующееся токсикозом, некомпенсированной потерей из-за поноса воды, калия, натрия, кальция, магния и других элементов"),
                    new HealthFeature("Миксоматоз", "Острое вирусное заболевание млекопитающих отряда зайцеобразных, характеризующееся серозно-гнойным конъюнктивитом и образованием опухолей в области головы, ануса и наружных половых органов")
            );
            healthFeatures.forEach(em::persist);
            em.flush();

            List<Staff> staffList = List.of(
                    new Staff("Иван", "Петров", "Терапевт", "Ветеринар", "+79161234567", "ivan.petrov@vetclinic.ru"),
                    new Staff("Ольга", "Смирнова", "Хирург", "Ветеринар", "+79169876543", "olga.smirnova@vetclinic.ru"),
                    new Staff("Алексей", "Козлов", "Кормление", "Волонтёр", null, null),
                    new Staff("Мария", "Новикова", "Пиар", "Волонтёр", null, "m.novikova@volunteer.org"),
                    new Staff("Елена", "Васнецова", "Онколог", "Ветеринар", "+79265554433", "e.vasnetsova@vetclinic.ru"),
                    new Staff("Дмитрий", "Фёдоров", "Терапевт", "Ветеринар", "+79163332211", "d.fedorov@vetclinic.ru")
            );
            staffList.forEach(em::persist);
            em.flush();

            Food foodBeef = new Food("Говядина", "Мясо");
            Food foodChicken = new Food("Куриное филе", "Мясо");
            Food foodTurkey = new Food("Индейка", "Мясо");
            Food foodSquid = new Food("Кальмар", "Морепродукты");
            List.of(foodBeef, foodChicken, foodTurkey, foodSquid).forEach(em::persist);
            em.flush();

            List<Aviary> aviaries = List.of(
                    new Aviary("Полярный климат", microclimates.get(0)),
                    new Aviary("Степь", microclimates.get(1)),
                    new Aviary("Пустыня", microclimates.get(2)),
                    new Aviary("Тропики", microclimates.get(3)),
                    new Aviary("Тайга", microclimates.get(4))
            );
            aviaries.forEach(em::persist);
            em.flush();

            List<Animal> animals = List.of(
                    new Animal("Американская норка", (short) 7, healthFeatures.get(2), aviaries.get(4)),
                    new Animal("Амурский тигр", (short) 12, null, aviaries.get(3)),
                    new Animal("Гиеновидная собака", (short) 5, healthFeatures.get(1), aviaries.get(2)),
                    new Animal("Бушменов заяц", (short) 4, healthFeatures.get(4), aviaries.get(1)),
                    new Animal("Белый медведь", (short) 6, healthFeatures.get(0), aviaries.get(0))
            );
            animals.forEach(em::persist);
            em.flush();

            List<Diet> diets = List.of(
                    new Diet(foodBeef, animals.get(0)),
                    new Diet(foodChicken, animals.get(1)),
                    new Diet(foodBeef, animals.get(1)),
                    new Diet(foodTurkey, animals.get(2)),
                    new Diet(foodSquid, animals.get(3)),
                    new Diet(foodChicken, animals.get(4)),
                    new Diet(foodTurkey, animals.get(4))
            );
            diets.forEach(em::persist);
            em.flush();

            List<Inspection> inspections = List.of(
                    new Inspection(
                            OffsetDateTime.of(2027, 10, 17, 10, 30, 0, 0, ZoneOffset.ofHours(3)),
                            staffList.get(2),    // Алексей Козлов (id=3)
                            animals.get(0)       // Американская норка
                    ),
                    new Inspection(
                            OffsetDateTime.of(2027, 8, 7, 13, 45, 0, 0, ZoneOffset.ofHours(3)),
                            staffList.get(0),    // Иван Петров (id=1)
                            animals.get(1)       // Амурский тигр
                    ),
                    new Inspection(
                            OffsetDateTime.of(2027, 1, 8, 10, 0, 0, 0, ZoneOffset.ofHours(3)),
                            staffList.get(4),    // Елена Васнецова (id=5)
                            animals.get(4)       // Белый медведь
                    )
            );
            inspections.forEach(em::persist);

            tx.commit();
            log.info("Тестовые данные для приюта успешно загружены");

        } catch (Exception e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            log.error("Ошибка при заполнении начальных данных", e);
            throw e;
        } finally {
            em.close();
        }
    }

}
