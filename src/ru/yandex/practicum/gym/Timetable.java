package ru.yandex.practicum.gym;

import java.util.*;


public class Timetable {

    private final Map<DayOfWeek, Map<TimeOfDay, List<TrainingSession>>> timetable = new HashMap<>();

    public void addNewTrainingSession(TrainingSession trainingSession) {
        timetable.computeIfAbsent(trainingSession.getDayOfWeek(), k -> new HashMap<>())
                .computeIfAbsent(trainingSession.getTimeOfDay(), k -> new ArrayList<>())
                .add(trainingSession);
    }

    public Map<TimeOfDay, List<TrainingSession>> getTrainingSessionsForDay(DayOfWeek dayOfWeek) {
        return timetable.getOrDefault(dayOfWeek, Collections.emptyMap());
    }

    public List<TrainingSession> getTrainingSessionsForDayAndTime(DayOfWeek dayOfWeek, TimeOfDay timeOfDay) {
        Map<TimeOfDay, List<TrainingSession>> dayMap = timetable.get(dayOfWeek);
        if (dayMap == null) {
            return Collections.emptyList();
        }
        return dayMap.getOrDefault(timeOfDay, Collections.emptyList());
    }

    public List<Integer> getCountByCoaches() {
        // Тренера идентифицирует связка Ф. И. О., поэтому Coach можно использовать как ключ:
        // его equals/hashCode сравнивают ровно фамилию, имя и отчество.
        Map<Coach, Integer> sessionsCountByCoach = new HashMap<>();
        for (Map<TimeOfDay, List<TrainingSession>> sessionsByTime : timetable.values()) {
            for (List<TrainingSession> sessions : sessionsByTime.values()) {
                for (TrainingSession trainingSession : sessions) {
                    sessionsCountByCoach.merge(trainingSession.getCoach(), 1, Integer::sum);
                }
            }
        }
        return sessionsCountByCoach.values().stream()
                .sorted(Comparator.reverseOrder())
                .toList();
    }
}

