package semester1.practice14;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.Map;

public class Task1TaskPriorityBoard {

    enum Priority {
        LOW, MEDIUM, HIGH, CRITICAL
    }

    public static void addTask(EnumMap<Priority, ArrayList<String>> board, Priority priority, String task) {
        ArrayList<String> list = board.getOrDefault(priority, new ArrayList<>());
        list.add(task);
        board.put(priority, list);
    }

    public static int getTasksCount(EnumMap<Priority, ArrayList<String>> board, Priority priority) {
        return board.getOrDefault(priority, new ArrayList<>()).size();
    }

    public static int removeCompletedTasks(EnumMap<Priority, ArrayList<String>> board) {
        int removed = 0;
        for (Map.Entry<Priority, ArrayList<String>> entry : board.entrySet()) {
            Priority p = entry.getKey();
            ArrayList<String> tasks = entry.getValue();
            Iterator<String> it = tasks.iterator();
            while (it.hasNext()) {
                String task = it.next();
                if (task.contains("[DONE]")) {
                    it.remove();
                    System.out.println("  Видалено через Iterator.remove(): " + task);
                    removed++;
                }
            }
        }
        return removed;
    }

    public static void printBoard(EnumMap<Priority, ArrayList<String>> board) {
        for (Priority p : board.keySet()) {
            ArrayList<String> tasks = board.get(p);
            System.out.println("  [" + p + "] (" + tasks.size() + " шт.): " + tasks);
        }
    }

    public static void main(String[] args) {
        EnumMap<Priority, ArrayList<String>> board = new EnumMap<>(Priority.class);

        for (Priority p : Priority.values()) {
            board.put(p, new ArrayList<>());
        }

        addTask(board, Priority.LOW, "Оновити README проєкту");
        addTask(board, Priority.LOW, "Очистити старі логи [DONE]");
        addTask(board, Priority.MEDIUM, "Додати unit-тести для сервісу");
        addTask(board, Priority.MEDIUM, "Налаштувати GitHub Actions [DONE]");
        addTask(board, Priority.HIGH, "Оптимізувати SQL-запит");
        addTask(board, Priority.HIGH, "Виправити баг авторизації [DONE]");
        addTask(board, Priority.CRITICAL, "Усунути витік пам'яті на проді");
        addTask(board, Priority.CRITICAL, "Відновити резервну копію БД [DONE]");

        System.out.println("ДОШКА ПРІОРИТЕТІВ ЗАДАЧ");
        System.out.println("Початковий стан (порядок enum LOW -> CRITICAL):");
        printBoard(board);
        System.out.println("Всього задач: " + (getTasksCount(board, Priority.LOW)
                + getTasksCount(board, Priority.MEDIUM)
                + getTasksCount(board, Priority.HIGH)
                + getTasksCount(board, Priority.CRITICAL)));

        System.out.println();
        System.out.println("Перевірка null-ключа в EnumMap:");
        try {
            board.put(null, new ArrayList<>());
        } catch (NullPointerException e) {
            System.out.println("  Зловили NullPointerException. EnumMap не тримає null-ключі, "
                    + "бо не може викликати ordinal() на null.");
        }

        System.out.println();
        System.out.println("Чистка виконаних задач через Iterator:");
        int removed = removeCompletedTasks(board);
        System.out.println("Всього видалено: " + removed);

        System.out.println();
        System.out.println("Після очищення:");
        printBoard(board);
    }
}