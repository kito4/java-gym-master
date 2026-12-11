package ru.yandex.practicum.gym;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TimetableTest {

    private static final Group CHILD_GROUP = new Group("Акробатика для детей", Age.CHILD, 60);
    private static final Group ADULT_GROUP = new Group("Акробатика для взрослых", Age.ADULT, 90);

    private static TrainingSession session(Coach coach, DayOfWeek day, int hour) {
        return new TrainingSession(CHILD_GROUP, coach, day, new TimeOfDay(hour, 0));
    }

    @Test
    @DisplayName("Пустое расписание — пустой результат")
    void testGetCountByCoachesEmptyTimetable() {
        Timetable timetable = new Timetable();

        List<Integer> counts = timetable.getCountByCoaches();

        assertTrue(counts.isEmpty(), "Для пустого расписания ожидался пустой список, а вернулось: " + counts);
    }

    @Test
    @DisplayName("Одно занятие одного тренера — [1]")
    void testGetCountByCoachesSingleSession() {
        Timetable timetable = new Timetable();
        Coach coach = new Coach("Васильев", "Николай", "Сергеевич");

        timetable.addNewTrainingSession(session(coach, DayOfWeek.MONDAY, 13));

        assertEquals(List.of(1), timetable.getCountByCoaches(),
                "Одна тренировка должна давать ровно одно занятие у единственного тренера");
    }

    @Test
    @DisplayName("Все занятия тренера учитываются, даже в разные дни и в разное время")
    void testGetCountByCoachesCountsAllSessionsOfSingleCoach() {
        Timetable timetable = new Timetable();
        Coach coach = new Coach("Васильев", "Николай", "Сергеевич");

        timetable.addNewTrainingSession(session(coach, DayOfWeek.MONDAY, 13));
        timetable.addNewTrainingSession(new TrainingSession(ADULT_GROUP, coach, DayOfWeek.THURSDAY, new TimeOfDay(20, 0)));
        timetable.addNewTrainingSession(session(coach, DayOfWeek.THURSDAY, 13));
        timetable.addNewTrainingSession(session(coach, DayOfWeek.SATURDAY, 10));

        assertEquals(List.of(4), timetable.getCountByCoaches(),
                "У единственного тренера должно быть учтено 4 тренировки");
    }

    @Test
    @DisplayName("Тренеры упорядочены по количеству тренировок по убыванию")
    void testGetCountByCoachesSortedByCountDescending() {
        Timetable timetable = new Timetable();
        Coach busy = new Coach("Васильев", "Николай", "Сергеевич");
        Coach medium = new Coach("John", "Николай", "Сергеевич");
        Coach rare = new Coach("Bob", "Николай", "Сергеевич");

        // Специально добавляем тренеров в порядке, не совпадающем с порядком результата
        timetable.addNewTrainingSession(session(rare, DayOfWeek.MONDAY, 9));
        timetable.addNewTrainingSession(session(medium, DayOfWeek.MONDAY, 11));
        timetable.addNewTrainingSession(session(busy, DayOfWeek.MONDAY, 13));
        timetable.addNewTrainingSession(session(medium, DayOfWeek.TUESDAY, 11));
        timetable.addNewTrainingSession(session(busy, DayOfWeek.TUESDAY, 13));
        timetable.addNewTrainingSession(session(busy, DayOfWeek.WEDNESDAY, 13));

        List<Integer> counts = timetable.getCountByCoaches();

        // У busy — 3, у medium — 2, у rare — 1, поэтому первым должен идти тренер с 3 занятиями
        assertEquals(List.of(3, 2, 1), counts,
                "Список должен идти по убыванию: сначала самый занятый тренер");
        assertEquals(3, counts.size(), "В результате должно быть по элементу на каждого тренера");
    }

    @Test
    @DisplayName("Связка Ф. И. О. идентифицирует тренера: разные объекты Coach с одинаковым ФИО — один тренер")
    void testGetCountByCoachesSameFullNameDifferentCoachObjects() {
        Timetable timetable = new Timetable();
        Coach firstObject = new Coach("Васильев", "Николай", "Сергеевич");
        Coach secondObject = new Coach("Васильев", "Николай", "Сергеевич");
        Coach other = new Coach("John", "Николай", "Сергеевич");

        timetable.addNewTrainingSession(session(firstObject, DayOfWeek.MONDAY, 13));
        timetable.addNewTrainingSession(session(secondObject, DayOfWeek.TUESDAY, 13));
        timetable.addNewTrainingSession(session(secondObject, DayOfWeek.SATURDAY, 10));
        timetable.addNewTrainingSession(session(other, DayOfWeek.FRIDAY, 18));

        assertEquals(List.of(3, 1), timetable.getCountByCoaches(),
                "Тренировки тренеров с одинаковым ФИО должны суммироваться, а не считаться отдельно");
    }

    @Test
    @DisplayName("Одинаковые фамилии у разных тренеров не склеиваются")
    void testGetCountByCoachesSameSurnameDifferentCoaches() {
        Timetable timetable = new Timetable();
        Coach ivanovIvan = new Coach("Иванов", "Иван", "Иванович");
        Coach ivanovPetr = new Coach("Иванов", "Пётр", "Иванович");

        timetable.addNewTrainingSession(session(ivanovIvan, DayOfWeek.MONDAY, 13));
        timetable.addNewTrainingSession(session(ivanovIvan, DayOfWeek.THURSDAY, 20));
        timetable.addNewTrainingSession(session(ivanovPetr, DayOfWeek.FRIDAY, 18));

        List<Integer> counts = timetable.getCountByCoaches();

        assertEquals(List.of(2, 1), counts,
                "Разные тренеры с одинаковой фамилией должны считаться раздельно");
        assertEquals(2, counts.size(), "Ожидалось два тренера, а вернулось: " + counts);
    }

    @Test
    @DisplayName("При равенстве количества тренировок в результате остаются все тренеры")
    void testGetCountByCoachesEqualCounts() {
        Timetable timetable = new Timetable();
        Coach first = new Coach("Васильев", "Николай", "Сергеевич");
        Coach second = new Coach("John", "Николай", "Сергеевич");
        Coach third = new Coach("Bob", "Николай", "Сергеевич");

        timetable.addNewTrainingSession(session(first, DayOfWeek.MONDAY, 13));
        timetable.addNewTrainingSession(session(second, DayOfWeek.MONDAY, 15));
        timetable.addNewTrainingSession(session(first, DayOfWeek.TUESDAY, 13));
        timetable.addNewTrainingSession(session(second, DayOfWeek.TUESDAY, 15));
        timetable.addNewTrainingSession(session(third, DayOfWeek.WEDNESDAY, 10));

        List<Integer> counts = timetable.getCountByCoaches();

        assertEquals(List.of(2, 2, 1), counts,
                "Все тренеры должны попасть в результат, даже если у них одинаковое количество занятий");
    }

    @Test
    @DisplayName("Порядок добавления занятий не влияет на результат")
    void testGetCountByCoachesDoesNotDependOnInsertionOrder() {
        Coach a = new Coach("Васильев", "Николай", "Сергеевич");
        Coach b = new Coach("John", "Николай", "Сергеевич");
        Coach c = new Coach("Bob", "Николай", "Сергеевич");

        Timetable firstOrder = new Timetable();
        firstOrder.addNewTrainingSession(session(a, DayOfWeek.MONDAY, 13));
        firstOrder.addNewTrainingSession(session(b, DayOfWeek.MONDAY, 15));
        firstOrder.addNewTrainingSession(session(c, DayOfWeek.TUESDAY, 10));
        firstOrder.addNewTrainingSession(session(a, DayOfWeek.WEDNESDAY, 13));

        Timetable secondOrder = new Timetable();
        secondOrder.addNewTrainingSession(session(c, DayOfWeek.TUESDAY, 10));
        secondOrder.addNewTrainingSession(session(a, DayOfWeek.WEDNESDAY, 13));
        secondOrder.addNewTrainingSession(session(b, DayOfWeek.MONDAY, 15));
        secondOrder.addNewTrainingSession(session(a, DayOfWeek.MONDAY, 13));

        assertEquals(firstOrder.getCountByCoaches(), secondOrder.getCountByCoaches(),
                "Результат не должен зависеть от порядка добавления занятий");
        assertEquals(List.of(2, 1, 1), firstOrder.getCountByCoaches());
    }

    @Test
    void testGetTrainingSessionsForDaySingleSession() {
        Timetable timetable = new Timetable();

        Group group = new Group("Акробатика для детей", Age.CHILD, 60);
        Coach coach = new Coach("Васильев", "Николай", "Сергеевич");
        TrainingSession singleTrainingSession = new TrainingSession(group, coach,
                DayOfWeek.MONDAY, new TimeOfDay(13, 0));

        timetable.addNewTrainingSession(singleTrainingSession);

        //Проверить, что за понедельник вернулось одно занятие
        //Проверить, что за вторник не вернулось занятий
    }

    @Test
    void testGetTrainingSessionsForDayMultipleSessions() {
        Timetable timetable = new Timetable();

        Coach coach = new Coach("Васильев", "Николай", "Сергеевич");

        Group groupAdult = new Group("Акробатика для взрослых", Age.ADULT, 90);
        TrainingSession thursdayAdultTrainingSession = new TrainingSession(groupAdult, coach,
                DayOfWeek.THURSDAY, new TimeOfDay(20, 0));

        timetable.addNewTrainingSession(thursdayAdultTrainingSession);

        Group groupChild = new Group("Акробатика для детей", Age.CHILD, 60);
        TrainingSession mondayChildTrainingSession = new TrainingSession(groupChild, coach,
                DayOfWeek.MONDAY, new TimeOfDay(13, 0));
        TrainingSession thursdayChildTrainingSession = new TrainingSession(groupChild, coach,
                DayOfWeek.THURSDAY, new TimeOfDay(13, 0));
        TrainingSession saturdayChildTrainingSession = new TrainingSession(groupChild, coach,
                DayOfWeek.SATURDAY, new TimeOfDay(10, 0));

        timetable.addNewTrainingSession(mondayChildTrainingSession);
        timetable.addNewTrainingSession(thursdayChildTrainingSession);
        timetable.addNewTrainingSession(saturdayChildTrainingSession);

        // Проверить, что за понедельник вернулось одно занятие
        // Проверить, что за четверг вернулось два занятия в правильном порядке: сначала в 13:00, потом в 20:00
        // Проверить, что за вторник не вернулось занятий
    }

    @Test
    void testGetTrainingSessionsForDayAndTime() {
        Timetable timetable = new Timetable();

        Group group = new Group("Акробатика для детей", Age.CHILD, 60);
        Coach coach = new Coach("Васильев", "Николай", "Сергеевич");
        TrainingSession singleTrainingSession = new TrainingSession(group, coach,
                DayOfWeek.MONDAY, new TimeOfDay(13, 0));

        timetable.addNewTrainingSession(singleTrainingSession);

        //Проверить, что за понедельник в 13:00 вернулось одно занятие
        //Проверить, что за понедельник в 14:00 не вернулось занятий
    }

}
