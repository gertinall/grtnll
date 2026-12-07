package semester1.practice13;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

class StudentGradeBook {

    private String studentName;
    private HashMap<String, Integer> grades = new HashMap<>();

    public StudentGradeBook(String studentName) {
        this.studentName = studentName;
    }

    public boolean setGrade(String subject, int score) {
        if (subject == null || subject.isEmpty()) {
            return false;
        }
        if (score < 0 || score > 100) {
            return false;
        }
        grades.put(subject, score);
        return true;
    }

    public int getGrade(String subject) {
        return grades.getOrDefault(subject, 0);
    }

    public double getAverageGrade() {
        if (grades.isEmpty()) {
            return 0.0;
        }
        int sum = 0;
        for (int score : grades.values()) {
            sum += score;
        }
        return (double) sum / grades.size();
    }

    public String getBestSubject() {
        if (grades.isEmpty()) {
            return "Немає";
        }
        String best = null;
        int max = -1;
        for (Map.Entry<String, Integer> entry : grades.entrySet()) {
            if (entry.getValue() > max) {
                max = entry.getValue();
                best = entry.getKey();
            }
        }
        return best;
    }

    public int removeFailingSubjects(int minPassScore) {
        int removed = 0;
        Iterator<Map.Entry<String, Integer>> it = grades.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> entry = it.next();
            if (entry.getValue() < minPassScore) {
                it.remove();
                removed++;
            }
        }
        return removed;
    }

    public HashMap<String, Integer> getGradesCopy() {
        return new HashMap<>(grades);
    }

    public String getStudentName() {
        return studentName;
    }

    public int size() {
        return grades.size();
    }
}

public class Task1StudentGradeBook {

    public static void main(String[] args) {
        System.out.println("================ ЕЛЕКТРОННИЙ ЖУРНАЛ СТУДЕНТА ================");

        StudentGradeBook book = new StudentGradeBook("Олександр Коваленко");
        System.out.println("Студент: " + book.getStudentName());

        book.setGrade("Java", 95);
        book.setGrade("Алгоритми", 82);
        book.setGrade("Вища математика", 54);
        book.setGrade("Бази даних", 89);
        book.setGrade("Фізика", 48);

        boolean ok = book.setGrade("Java", 120);
        if (!ok) {
            System.out.println("Відхилено некоректну оцінку: Java -> 120");
        }

        System.out.println();
        System.out.println("--- Стан до відсіву (5 предметів) ---");
        System.out.println("Середній бал: " + book.getAverageGrade());
        System.out.println("Найкращий предмет: " + book.getBestSubject()
                + " (" + book.getGrade(book.getBestSubject()) + ")");
        System.out.println("Оцінка з Англійська (getOrDefault): " + book.getGrade("Англійська"));

        System.out.println();
        System.out.println("--- Очищення нескладених предметів (< 60) через Iterator ---");
        int removed = book.removeFailingSubjects(60);
        System.out.println("Видалено предметів: " + removed);
        System.out.println("Залишилось предметів: " + book.size());
        System.out.println("Новий середній бал: " + book.getAverageGrade());

        System.out.println();
        System.out.println("--- Перевірка захисної копії ---");
        HashMap<String, Integer> copy = book.getGradesCopy();
        copy.clear();
        System.out.println("Розмір copy після clear(): " + copy.size()
                + " | Розмір у журналі: " + book.size());

        System.out.println("================================================================");
    }
}