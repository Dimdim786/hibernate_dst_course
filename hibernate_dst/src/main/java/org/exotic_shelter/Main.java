package org.exotic_shelter;

import org.exotic_shelter.entity.*;
import org.exotic_shelter.service.*;
import org.exotic_shelter.util.DataSeeder;
import org.exotic_shelter.util.HibernateUtil;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        HibernateUtil.getEntityManagerFactory();
        DataSeeder.seed();
        System.out.println("=== База данных приюта для экзотических животных готова ===\n");

        while (true) {
            printMainMenu();
            int choice = readInt();
            switch (choice) {
                case 1 -> staffMenu();
                case 2 -> microclimateMenu();
                case 3 -> healthFeaturesMenu();
                case 4 -> foodMenu();
                case 5 -> aviaryMenu();
                case 6 -> animalMenu();
                case 7 -> dietMenu();
                case 8 -> inspectionMenu();
                case 0 -> {
                    HibernateUtil.close();
                    System.out.println("Выход из программы.");
                    return;
                }
                default -> System.out.println("Неверный выбор. Попробуйте снова.");
            }
        }
    }

    private static void printMainMenu() {
        System.out.println("\n    ГЛАВНОЕ МЕНЮ ПРИЮТА");
        System.out.println(" 1 - Сотрудники               ");
        System.out.println(" 2 - Микроклимат              ");
        System.out.println(" 3 - Особенности здоровья     ");
        System.out.println(" 4 - Корма                    ");
        System.out.println(" 5 - Вольеры                  ");
        System.out.println(" 6 - Животные                 ");
        System.out.println(" 7 - Рацион                   ");
        System.out.println(" 8 - Осмотры                  ");
        System.out.println(" 0 - Выход                    ");
        System.out.print("Ваш выбор: ");
    }


    private static void staffMenu() {
        StaffService svc = new StaffService();
        while (true) {
            System.out.println("\n-- СОТРУДНИКИ --");
            System.out.println("1 - Все сотрудники");
            System.out.println("2 - Найти по ID");
            System.out.println("3 - Найти по имени и фамилии");
            System.out.println("4 - Найти по телефону");
            System.out.println("5 - Найти по email");
            System.out.println("6 - Найти по специализации");
            System.out.println("7 - Создать");
            System.out.println("8 - Обновить");
            System.out.println("9 - Удалить");
            System.out.println("0 - Назад");
            System.out.print("Выбор: ");
            int c = readInt();
            try {
                switch (c) {
                    case 1 -> svc.getAll().forEach(System.out::println);
                    case 2 -> {
                        System.out.print("ID: ");
                        System.out.println(svc.getById(readInt()));
                    }
                    case 3 -> {
                        System.out.print("Имя: ");
                        String fn = readLine();
                        System.out.print("Фамилия: ");
                        String ln = readLine();
                        svc.findByName(fn, ln).forEach(System.out::println);
                    }
                    case 4 -> {
                        System.out.print("Телефон: ");
                        svc.findByPhone(readLine()).ifPresentOrElse(
                                System.out::println,
                                () -> System.out.println("Не найден"));
                    }
                    case 5 -> {
                        System.out.print("Email: ");
                        svc.findByEmail(readLine()).ifPresentOrElse(
                                System.out::println,
                                () -> System.out.println("Не найден"));
                    }
                    case 6 -> {
                        System.out.print("Специализация: ");
                        svc.findBySpecialization(readLine()).forEach(System.out::println);
                    }
                    case 7 -> {
                        System.out.print("Имя: ");
                        String fn = readLine();
                        System.out.print("Фамилия: ");
                        String ln = readLine();
                        System.out.print("Специализация: ");
                        String spec = readLine();
                        System.out.print("Должность: ");
                        String post = readLine();
                        System.out.print("Телефон (или Enter): ");
                        String phone = readLine();
                        System.out.print("Email (или Enter): ");
                        String email = readLine();
                        if (phone.isEmpty()) phone = null;
                        if (email.isEmpty()) email = null;
                        Staff st = new Staff(fn, ln, spec, post, phone, email);
                        Staff created = svc.create(st);
                        System.out.println("Создан сотрудник с id=" + created.getId());
                    }
                    case 8 -> {
                        System.out.print("ID сотрудника для обновления: ");
                        int id = readInt();
                        Staff st = svc.getById(id);
                        System.out.print("Новое имя (" + st.getFirstName() + "): ");
                        String fn = readLine();
                        if (!fn.isEmpty()) st.setFirstName(fn);
                        System.out.print("Новая фамилия (" + st.getLastName() + "): ");
                        String ln = readLine();
                        if (!ln.isEmpty()) st.setLastName(ln);
                        System.out.print("Новая специализация (" + st.getSpecialization() + "): ");
                        String spec = readLine();
                        if (!spec.isEmpty()) st.setSpecialization(spec);
                        System.out.print("Новая должность (" + st.getPost() + "): ");
                        String post = readLine();
                        if (!post.isEmpty()) st.setPost(post);
                        System.out.print("Новый телефон (" + st.getPhone() + "): ");
                        String phone = readLine();
                        if (!phone.isEmpty()) st.setPhone(phone);
                        System.out.print("Новый email (" + st.getEmail() + "): ");
                        String email = readLine();
                        if (!email.isEmpty()) st.setEmail(email);
                        svc.update(st);
                        System.out.println("Обновлено.");
                    }
                    case 9 -> {
                        System.out.print("ID для удаления: ");
                        if (svc.delete(readInt())) {
                            System.out.println("Удалён.");
                        } else {
                            System.out.println("Не найден.");
                        }
                    }
                    case 0 -> { return; }
                    default -> System.out.println("Неверный выбор");
                }
            } catch (Exception e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private static void microclimateMenu() {
        MicroclimateService svc = new MicroclimateService();
        while (true) {
            System.out.println("\n-- МИКРОКЛИМАТ --");
            System.out.println("1 - Все записи");
            System.out.println("2 - Найти по ID");
            System.out.println("3 - Найти по влажности");
            System.out.println("4 - Найти по температуре");
            System.out.println("5 - Создать");
            System.out.println("6 - Обновить");
            System.out.println("7 - Удалить");
            System.out.println("0 - Назад");
            System.out.print("Выбор: ");
            int c = readInt();
            try {
                switch (c) {
                    case 1 -> svc.getAll().forEach(System.out::println);
                    case 2 -> {
                        System.out.print("ID: ");
                        System.out.println(svc.getById(readInt()));
                    }
                    case 3 -> {
                        System.out.print("Влажность (0.00-100.00): ");
                        svc.getByHumidity(readBigDecimal()).forEach(System.out::println);
                    }
                    case 4 -> {
                        System.out.print("Температура (-50.00-50.00): ");
                        svc.getByTemperature(readBigDecimal()).forEach(System.out::println);
                    }
                    case 5 -> {
                        System.out.print("Влажность: ");
                        BigDecimal hum = readBigDecimal();
                        System.out.print("Температура: ");
                        BigDecimal temp = readBigDecimal();
                        Microclimate mc = new Microclimate(hum, temp);
                        Microclimate created = svc.create(mc);
                        System.out.println("Создан микроклимат с id=" + created.getId());
                    }
                    case 6 -> {
                        System.out.print("ID микроклимата: ");
                        int id = readInt();
                        Microclimate mc = svc.getById(id);
                        System.out.print("Новая влажность (" + mc.getHumidity() + "): ");
                        String hum = readLine();
                        if (!hum.isEmpty()) mc.setHumidity(new BigDecimal(hum));
                        System.out.print("Новая температура (" + mc.getTemperature() + "): ");
                        String temp = readLine();
                        if (!temp.isEmpty()) mc.setTemperature(new BigDecimal(temp));
                        svc.update(mc);
                        System.out.println("Обновлено.");
                    }
                    case 7 -> {
                        System.out.print("ID для удаления: ");
                        System.out.println(svc.delete(readInt()) ? "Удалён." : "Не найден.");
                    }
                    case 0 -> { return; }
                    default -> System.out.println("Неверный выбор");
                }
            } catch (Exception e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private static void healthFeaturesMenu() {
        HealthFeatureService svc = new HealthFeatureService();
        while (true) {
            System.out.println("\n-- ОСОБЕННОСТИ ЗДОРОВЬЯ --");
            System.out.println("1 - Все записи");
            System.out.println("2 - Найти по ID");
            System.out.println("3 - Найти по названию");
            System.out.println("4 - Создать");
            System.out.println("5 - Обновить");
            System.out.println("6 - Удалить");
            System.out.println("0 - Назад");
            System.out.print("Выбор: ");
            int c = readInt();
            try {
                switch (c) {
                    case 1 -> svc.getAll().forEach(System.out::println);
                    case 2 -> {
                        System.out.print("ID: ");
                        System.out.println(svc.getById(readInt()));
                    }
                    case 3 -> {
                        System.out.print("Название: ");
                        svc.getByName(readLine()).ifPresentOrElse(
                                System.out::println,
                                () -> System.out.println("Не найдено"));
                    }
                    case 4 -> {
                        System.out.print("Название: ");
                        String name = readLine();
                        System.out.print("Описание: ");
                        String desc = readLine();
                        HealthFeature hf = new HealthFeature(name, desc);
                        HealthFeature created = svc.create(hf);
                        System.out.println("Создана особенность с id=" + created.getId());
                    }
                    case 5 -> {
                        System.out.print("ID: ");
                        int id = readInt();
                        HealthFeature hf = svc.getById(id);
                        System.out.print("Новое название (" + hf.getName() + "): ");
                        String name = readLine();
                        if (!name.isEmpty()) hf.setName(name);
                        System.out.print("Новое описание (" + hf.getDescription() + "): ");
                        String desc = readLine();
                        if (!desc.isEmpty()) hf.setDescription(desc);
                        svc.update(hf);
                        System.out.println("Обновлено.");
                    }
                    case 6 -> {
                        System.out.print("ID для удаления: ");
                        System.out.println(svc.delete(readInt()) ? "Удалена." : "Не найдена.");
                    }
                    case 0 -> { return; }
                    default -> System.out.println("Неверный выбор");
                }
            } catch (Exception e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private static void foodMenu() {
        FoodService svc = new FoodService();
        while (true) {
            System.out.println("\n-- КОРМА --");
            System.out.println("1 - Все корма");
            System.out.println("2 - Найти по ID");
            System.out.println("3 - Найти по названию");
            System.out.println("4 - Найти по группе продуктов");
            System.out.println("5 - Создать");
            System.out.println("6 - Обновить");
            System.out.println("7 - Удалить");
            System.out.println("0 - Назад");
            System.out.print("Выбор: ");
            int c = readInt();
            try {
                switch (c) {
                    case 1 -> svc.getAll().forEach(System.out::println);
                    case 2 -> {
                        System.out.print("ID: ");
                        System.out.println(svc.getById(readInt()));
                    }
                    case 3 -> {
                        System.out.print("Название: ");
                        svc.getByName(readLine()).ifPresentOrElse(
                                System.out::println,
                                () -> System.out.println("Не найден"));
                    }
                    case 4 -> {
                        System.out.print("Группа продуктов: ");
                        svc.getByProductGroup(readLine()).forEach(System.out::println);
                    }
                    case 5 -> {
                        System.out.print("Название корма: ");
                        String name = readLine();
                        System.out.print("Группа продуктов: ");
                        String group = readLine();
                        Food food = new Food(name, group);
                        Food created = svc.create(food);
                        System.out.println("Создан корм с id=" + created.getId());
                    }
                    case 6 -> {
                        System.out.print("ID корма: ");
                        int id = readInt();
                        Food f = svc.getById(id);
                        System.out.print("Новое название (" + f.getName() + "): ");
                        String name = readLine();
                        if (!name.isEmpty()) f.setName(name);
                        System.out.print("Новая группа (" + f.getProductGroup() + "): ");
                        String group = readLine();
                        if (!group.isEmpty()) f.setProductGroup(group);
                        svc.update(f);
                        System.out.println("Обновлён.");
                    }
                    case 7 -> {
                        System.out.print("ID для удаления: ");
                        System.out.println(svc.delete(readInt()) ? "Удалён." : "Не найден.");
                    }
                    case 0 -> { return; }
                    default -> System.out.println("Неверный выбор");
                }
            } catch (Exception e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private static void aviaryMenu() {
        AviaryService svc = new AviaryService();
        MicroclimateService mcSvc = new MicroclimateService();
        while (true) {
            System.out.println("\n-- ВОЛЬЕРЫ --");
            System.out.println("1 - Все вольеры");
            System.out.println("2 - Найти по ID");
            System.out.println("3 - Найти по названию");
            System.out.println("4 - Найти по ID микроклимата");
            System.out.println("5 - Создать");
            System.out.println("6 - Обновить");
            System.out.println("7 - Удалить");
            System.out.println("0 - Назад");
            System.out.print("Выбор: ");
            int c = readInt();
            try {
                switch (c) {
                    case 1 -> svc.getAll().forEach(System.out::println);
                    case 2 -> {
                        System.out.print("ID: ");
                        System.out.println(svc.getById(readInt()));
                    }
                    case 3 -> {
                        System.out.print("Название: ");
                        svc.getByName(readLine()).forEach(System.out::println);
                    }
                    case 4 -> {
                        System.out.print("ID микроклимата: ");
                        svc.getByMicroclimateId(readInt()).forEach(System.out::println);
                    }
                    case 5 -> {
                        System.out.print("Название вольера: ");
                        String name = readLine();
                        System.out.print("ID микроклимата: ");
                        int mcId = readInt();
                        Microclimate mc = mcSvc.getById(mcId);
                        Aviary aviary = new Aviary(name, mc);
                        Aviary created = svc.create(aviary);
                        System.out.println("Создан вольер с id=" + created.getId());
                    }
                    case 6 -> {
                        System.out.print("ID вольера: ");
                        int id = readInt();
                        Aviary a = svc.getById(id);
                        System.out.print("Новое название (" + a.getName() + "): ");
                        String name = readLine();
                        if (!name.isEmpty()) a.setName(name);
                        System.out.print("Новый ID микроклимата (" + a.getMicroclimate().getId() + "): ");
                        String mcStr = readLine();
                        if (!mcStr.isEmpty()) {
                            Microclimate newMc = mcSvc.getById(Integer.parseInt(mcStr));
                            a.setMicroclimate(newMc);
                        }
                        svc.update(a);
                        System.out.println("Обновлён.");
                    }
                    case 7 -> {
                        System.out.print("ID для удаления: ");
                        System.out.println(svc.delete(readInt()) ? "Удалён." : "Не найден.");
                    }
                    case 0 -> { return; }
                    default -> System.out.println("Неверный выбор");
                }
            } catch (Exception e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private static void animalMenu() {
        AnimalService svc = new AnimalService();
        HealthFeatureService hfSvc = new HealthFeatureService();
        AviaryService avSvc = new AviaryService();

        while (true) {
            System.out.println("\n-- ЖИВОТНЫЕ --");
            System.out.println("1 - Все животные");
            System.out.println("2 - Найти по ID");
            System.out.println("3 - Найти по виду");
            System.out.println("4 - Найти старше N лет");
            System.out.println("5 - Найти по болезни (ID)");
            System.out.println("6 - Найти по вольеру (ID)");
            System.out.println("7 - Переместить в другой вольер");
            System.out.println("8 - Создать");
            System.out.println("9 - Пакетная вставка (batch)");
            System.out.println("10 - Обновить");
            System.out.println("11 - Удалить");
            System.out.println("12 - Топ-5 по осмотрам");
            System.out.println("13 - Последний осмотр каждого животного");
            System.out.println("14 - Животные без осмотра N дней");
            System.out.println("0 - Назад");
            System.out.print("Выбор: ");
            int c = readInt();
            try {
                switch (c) {
                    case 1 -> svc.getAll().forEach(System.out::println);
                    case 2 -> {
                        System.out.print("ID: ");
                        System.out.println(svc.getById(readInt()));
                    }
                    case 3 -> {
                        System.out.print("Вид: ");
                        svc.getBySpecies(readLine()).forEach(System.out::println);
                    }
                    case 4 -> {
                        System.out.print("Минимальный возраст: ");
                        svc.getByAgeGreaterThan((short) readInt()).forEach(System.out::println);
                    }
                    case 5 -> {
                        System.out.print("ID болезни (Enter для без болезни): ");
                        String s = readLine();
                        HealthFeature disease = null;
                        if (!s.isEmpty()) {
                            disease = hfSvc.getById(Integer.parseInt(s));
                        }
                        svc.getByDisease(disease).forEach(System.out::println);
                    }
                    case 6 -> {
                        System.out.print("ID вольера (Enter для без вольера): ");
                        String s = readLine();
                        Aviary aviary = null;
                        if (!s.isEmpty()) {
                            aviary = avSvc.getById(Integer.parseInt(s));
                        }
                        svc.getByAviary(aviary).forEach(System.out::println);
                    }
                    case 7 -> {
                        System.out.print("ID животного: ");
                        int animalId = readInt();
                        System.out.print("Новый ID вольера (Enter для 'без вольера'): ");
                        String s = readLine();
                        Aviary newAviary = null;
                        if (!s.isEmpty()) {
                            newAviary = avSvc.getById(Integer.parseInt(s));
                        }
                        Animal moved = svc.moveToAviary(animalId, newAviary);
                        System.out.println("Перемещён: " + moved);
                    }
                    case 8 -> {
                        System.out.print("Вид: ");
                        String species = readLine();
                        System.out.print("Возраст: ");
                        short age = (short) readInt();
                        System.out.print("ID болезни (Enter если нет): ");
                        String ds = readLine();
                        HealthFeature disease = null;
                        if (!ds.isEmpty()) {
                            disease = hfSvc.getById(Integer.parseInt(ds));
                        }
                        System.out.print("ID вольера (Enter если нет): ");
                        String as = readLine();
                        Aviary aviary = null;
                        if (!as.isEmpty()) {
                            aviary = avSvc.getById(Integer.parseInt(as));
                        }
                        Animal animal = new Animal(species, age, disease, aviary);
                        Animal created = svc.create(animal);
                        System.out.println("Создано животное с id=" + created.getId());
                    }
                    case 9 -> {
                        System.out.print("Сколько животных добавить? ");
                        int count = readInt();
                        java.util.List<Animal> batch = new java.util.ArrayList<>();
                        for (int i = 0; i < count; i++) {
                            System.out.println("Животное #" + (i + 1));
                            System.out.print("Вид: ");
                            String sp = readLine();
                            System.out.print("Возраст: ");
                            short ag = (short) readInt();
                            System.out.print("ID болезни (Enter если нет): ");
                            String ds = readLine();
                            HealthFeature di = null;
                            if (!ds.isEmpty()) di = hfSvc.getById(Integer.parseInt(ds));
                            System.out.print("ID вольера (Enter если нет): ");
                            String as = readLine();
                            Aviary ai = null;
                            if (!as.isEmpty()) ai = avSvc.getById(Integer.parseInt(as));
                            batch.add(new Animal(sp, ag, di, ai));
                        }
                        int inserted = svc.createBatch(batch);
                        System.out.println("Вставлено записей: " + inserted);
                    }
                    case 10 -> {
                        System.out.print("ID животного: ");
                        int id = readInt();
                        Animal an = svc.getById(id);
                        System.out.print("Новый вид (" + an.getBiologicalSpecies() + "): ");
                        String sp = readLine();
                        if (!sp.isEmpty()) an.setBiologicalSpecies(sp);
                        System.out.print("Новый возраст (" + an.getAge() + "): ");
                        String ag = readLine();
                        if (!ag.isEmpty()) an.setAge(Short.parseShort(ag));
                        System.out.print("Новый ID болезни (" + (an.getDisease() != null ? an.getDisease().getId() : "нет") + "): ");
                        String ds = readLine();
                        if (!ds.isEmpty()) {
                            if (ds.equalsIgnoreCase("null") || ds.isEmpty()) {
                                an.setDisease(null);
                            } else {
                                an.setDisease(hfSvc.getById(Integer.parseInt(ds)));
                            }
                        }
                        System.out.print("Новый ID вольера (" + (an.getAviary() != null ? an.getAviary().getId() : "нет") + "): ");
                        String as = readLine();
                        if (!as.isEmpty()) {
                            if (as.equalsIgnoreCase("null") || as.isEmpty()) {
                                an.setAviary(null);
                            } else {
                                an.setAviary(avSvc.getById(Integer.parseInt(as)));
                            }
                        }
                        svc.update(an);
                        System.out.println("Обновлено.");
                    }
                    case 11 -> {
                        System.out.print("ID для удаления: ");
                        System.out.println(svc.delete(readInt()) ? "Удалён." : "Не найден.");
                    }
                    case 12 -> {
                        System.out.println("Топ-5 самых осматриваемых:");
                        List<Object[]> top = svc.getTop5MostInspected();
                        for (Object[] row : top) {
                            Animal a = (Animal) row[0];
                            Long cnt = (Long) row[1];
                            System.out.printf("ID=%d, вид=%s, возраст=%d, осмотров=%d%n",
                                    a.getId(), a.getBiologicalSpecies(), a.getAge(), cnt);
                        }
                    }
                    case 13 -> {
                        System.out.println("Последние осмотры:");
                        List<Object[]> last = svc.getAnimalsWithLastInspection();
                        for (Object[] row : last) {
                            Animal a = (Animal) row[0];
                            OffsetDateTime lastDate = (OffsetDateTime) row[1];
                            System.out.printf("ID=%d, вид=%s, возраст=%d, последний осмотр=%s%n",
                                    a.getId(), a.getBiologicalSpecies(), a.getAge(), lastDate);
                        }
                    }
                    case 14 -> {
                        System.out.print("Количество дней: ");
                        int days = readInt();
                        List<Animal> notInsp = svc.getAnimalsNotInspectedSince(days);
                        if (notInsp.isEmpty()) {
                            System.out.println("Все животные осматривались недавно.");
                        } else {
                            notInsp.forEach(System.out::println);
                        }
                    }
                    case 0 -> { return; }
                    default -> System.out.println("Неверный выбор");
                }
            } catch (Exception e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private static void dietMenu() {
        DietService svc = new DietService();
        FoodService foodSvc = new FoodService();
        AnimalService animalSvc = new AnimalService();
        while (true) {
            System.out.println("\n-- РАЦИОН --");
            System.out.println("1 - Все записи");
            System.out.println("2 - Найти по ID");
            System.out.println("3 - Найти по ID корма");
            System.out.println("4 - Найти по ID животного");
            System.out.println("5 - Создать");
            System.out.println("6 - Обновить");
            System.out.println("7 - Удалить");
            System.out.println("0 - Назад");
            System.out.print("Выбор: ");
            int c = readInt();
            try {
                switch (c) {
                    case 1 -> svc.getAll().forEach(System.out::println);
                    case 2 -> {
                        System.out.print("ID: ");
                        System.out.println(svc.getById(readInt()));
                    }
                    case 3 -> {
                        System.out.print("ID корма: ");
                        int foodId = readInt();
                        Food food = foodSvc.getById(foodId);
                        svc.getByFood(food).forEach(System.out::println);
                    }
                    case 4 -> {
                        System.out.print("ID животного: ");
                        int animalId = readInt();
                        Animal animal = animalSvc.getById(animalId);
                        svc.getByAnimal(animal).forEach(System.out::println);
                    }
                    case 5 -> {
                        System.out.print("ID корма: ");
                        int foodId = readInt();
                        Food food = foodSvc.getById(foodId);
                        System.out.print("ID животного: ");
                        int animalId = readInt();
                        Animal animal = animalSvc.getById(animalId);
                        Diet diet = new Diet(food, animal);
                        Diet created = svc.create(diet);
                        System.out.println("Создана запись рациона с id=" + created.getId());
                    }
                    case 6 -> {
                        System.out.print("ID записи: ");
                        int id = readInt();
                        Diet d = svc.getById(id);
                        System.out.print("Новый ID корма (" + d.getFood().getId() + "): ");
                        String fs = readLine();
                        if (!fs.isEmpty()) {
                            Food newFood = foodSvc.getById(Integer.parseInt(fs));
                            d.setFood(newFood);
                        }
                        System.out.print("Новый ID животного (" + d.getAnimal().getId() + "): ");
                        String as = readLine();
                        if (!as.isEmpty()) {
                            Animal newAnimal = animalSvc.getById(Integer.parseInt(as));
                            d.setAnimal(newAnimal);
                        }
                        svc.update(d);
                        System.out.println("Обновлена.");
                    }
                    case 7 -> {
                        System.out.print("ID для удаления: ");
                        System.out.println(svc.delete(readInt()) ? "Удалена." : "Не найдена.");
                    }
                    case 0 -> { return; }
                    default -> System.out.println("Неверный выбор");
                }
            } catch (Exception e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private static void inspectionMenu() {
        InspectionService svc = new InspectionService();
        StaffService staffSvc = new StaffService();
        AnimalService animalSvc = new AnimalService();
        while (true) {
            System.out.println("\n-- ОСМОТРЫ --");
            System.out.println("1 - Все осмотры");
            System.out.println("2 - Найти по ID");
            System.out.println("3 - Найти по ID сотрудника");
            System.out.println("4 - Найти по ID животного");
            System.out.println("5 - Найти по точной дате");
            System.out.println("6 - Статистика осмотров сотрудников за период");
            System.out.println("7 - Создать");
            System.out.println("8 - Пакетная вставка (batch)");
            System.out.println("9 - Обновить");
            System.out.println("10 - Удалить");
            System.out.println("0 - Назад");
            System.out.print("Выбор: ");
            int c = readInt();
            try {
                switch (c) {
                    case 1 -> svc.getAll().forEach(System.out::println);
                    case 2 -> {
                        System.out.print("ID: ");
                        System.out.println(svc.getById(readInt()));
                    }
                    case 3 -> {
                        System.out.print("ID сотрудника: ");
                        int empId = readInt();
                        Staff employee = staffSvc.getById(empId);
                        svc.getByEmployee(employee).forEach(System.out::println);
                    }
                    case 4 -> {
                        System.out.print("ID животного: ");
                        int patId = readInt();
                        Animal patient = animalSvc.getById(patId);
                        svc.getByPatient(patient).forEach(System.out::println);
                    }
                    case 5 -> {
                        System.out.print("Дата и время (ГГГГ-ММ-ДД ЧЧ:ММ): ");
                        String dateStr = readLine();
                        OffsetDateTime odt = LocalDateTime.parse(dateStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
                                .atOffset(ZoneOffset.ofHours(3));
                        svc.getByDate(odt).forEach(System.out::println);
                    }
                    case 6 -> {
                        System.out.print("Начало периода (ГГГГ-ММ-ДД ЧЧ:ММ): ");
                        OffsetDateTime from = parseDateTime(readLine());
                        System.out.print("Конец периода (ГГГГ-ММ-ДД ЧЧ:ММ): ");
                        OffsetDateTime to = parseDateTime(readLine());
                        List<Object[]> stats = svc.getStaffInspectionStats(from, to);
                        for (Object[] row : stats) {
                            Staff s = (Staff) row[0];
                            Long cnt = (Long) row[1];
                            System.out.printf("ID=%d, %s %s, осмотров=%d%n",
                                    s.getId(), s.getFirstName(), s.getLastName(), cnt);
                        }
                    }
                    case 7 -> {
                        System.out.print("Дата и время (ГГГГ-ММ-ДД ЧЧ:ММ): ");
                        OffsetDateTime dt = parseDateTime(readLine());
                        System.out.print("ID сотрудника: ");
                        int empId = readInt();
                        Staff employee = staffSvc.getById(empId);
                        System.out.print("ID животного: ");
                        int patId = readInt();
                        Animal patient = animalSvc.getById(patId);
                        Inspection insp = new Inspection(dt, employee, patient);
                        Inspection created = svc.create(insp);
                        System.out.println("Создан осмотр с id=" + created.getId());
                    }
                    case 8 -> {
                        System.out.print("Сколько осмотров добавить? ");
                        int cnt = readInt();
                        java.util.List<Inspection> batch = new java.util.ArrayList<>();
                        for (int i = 0; i < cnt; i++) {
                            System.out.println("Осмотр #" + (i + 1));
                            System.out.print("Дата и время (ГГГГ-ММ-ДД ЧЧ:ММ): ");
                            OffsetDateTime dt = parseDateTime(readLine());
                            System.out.print("ID сотрудника: ");
                            int eid = readInt();
                            Staff emp = staffSvc.getById(eid);
                            System.out.print("ID животного: ");
                            int pid = readInt();
                            Animal pat = animalSvc.getById(pid);
                            batch.add(new Inspection(dt, emp, pat));
                        }
                        int inserted = svc.createBatch(batch);
                        System.out.println("Вставлено осмотров: " + inserted);
                    }
                    case 9 -> {
                        System.out.print("ID осмотра: ");
                        int id = readInt();
                        Inspection insp = svc.getById(id);
                        System.out.print("Новая дата и время (ГГГГ-ММ-ДД ЧЧ:ММ) (" + insp.getDate() + "): ");
                        String ds = readLine();
                        if (!ds.isEmpty()) insp.setDate(parseDateTime(ds));
                        System.out.print("Новый ID сотрудника (" + insp.getEmployee().getId() + "): ");
                        String es = readLine();
                        if (!es.isEmpty()) {
                            insp.setEmployee(staffSvc.getById(Integer.parseInt(es)));
                        }
                        System.out.print("Новый ID животного (" + insp.getPatient().getId() + "): ");
                        String ps = readLine();
                        if (!ps.isEmpty()) {
                            insp.setPatient(animalSvc.getById(Integer.parseInt(ps)));
                        }
                        svc.update(insp);
                        System.out.println("Обновлён.");
                    }
                    case 10 -> {
                        System.out.print("ID для удаления: ");
                        System.out.println(svc.delete(readInt()) ? "Удалён." : "Не найден.");
                    }
                    case 0 -> { return; }
                    default -> System.out.println("Неверный выбор");
                }
            } catch (Exception e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private static int readInt() {
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Введите целое число: ");
            }
        }
    }

    private static String readLine() {
        return scanner.nextLine().trim();
    }

    private static BigDecimal readBigDecimal() {
        while (true) {
            try {
                return new BigDecimal(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Введите число (например, 55.00): ");
            }
        }
    }

    private static OffsetDateTime parseDateTime(String input) {
        return LocalDateTime.parse(input, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
                .atOffset(ZoneOffset.ofHours(3));
    }
}