package semester1.practice14;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;

public class Task2LeaderboardSortedRegistry {

    static class LeaderboardRegistry {
        private final Map<String, Integer> playerScores = new HashMap<>();
        private final NavigableMap<Integer, String> rankedPlayers =
                new TreeMap<>(Collections.reverseOrder());

        public void registerOrUpdatePlayer(String nickname, int newScore) {
            if (nickname == null || nickname.isEmpty()) {
                throw new IllegalArgumentException("нік не може бути порожнім");
            }

            if (playerScores.containsKey(nickname)) {
                int oldScore = playerScores.get(nickname);
                rankedPlayers.remove(oldScore);
                System.out.println("  Оновили " + nickname + ": " + oldScore + " -> " + newScore);
            }

            playerScores.put(nickname, newScore);
            rankedPlayers.put(newScore, nickname);
        }

        public int getScore(String nickname) {
            return playerScores.getOrDefault(nickname, -1);
        }

        public void printTopPlayers(int limit) {
            int i = 0;
            for (Map.Entry<Integer, String> e : rankedPlayers.entrySet()) {
                if (i >= limit) break;
                i++;
                System.out.println("    #" + i + " | " + e.getValue() + " - " + e.getKey());
            }
        }

        public Map<Integer, String> getPlayersInScoreRange(int maxScore, int minScore) {
            return new TreeMap<>(rankedPlayers.subMap(maxScore, true, minScore, true));
        }

        public Map<String, Integer> getScoresSnapshot() {
            return new HashMap<>(playerScores);
        }

        public int size() {
            return playerScores.size();
        }

        public Map.Entry<Integer, String> firstEntry() {
            return rankedPlayers.firstEntry();
        }

        public Map.Entry<Integer, String> lastEntry() {
            return rankedPlayers.lastEntry();
        }

        public NavigableMap<Integer, String> getRanked() {
            return rankedPlayers;
        }
    }

    public static void main(String[] args) {
        LeaderboardRegistry reg = new LeaderboardRegistry();

        System.out.println("РЕЙТИНГОВА ТАБЛИЦЯ ГРАВЦІВ");
        reg.registerOrUpdatePlayer("CyberWolf", 1450);
        reg.registerOrUpdatePlayer("NovaStar", 2100);
        reg.registerOrUpdatePlayer("ByteNinja", 1820);
        reg.registerOrUpdatePlayer("PixelQueen", 2480);
        reg.registerOrUpdatePlayer("ShadowFox", 1290);
        reg.registerOrUpdatePlayer("IronByte", 1960);

        System.out.println("Зареєстровано 6 гравців");

        System.out.println();
        System.out.println("Оновлення рахунку ByteNinja:");
        reg.registerOrUpdatePlayer("ByteNinja", 2220);

        System.out.println();
        System.out.println("Пошук балів (HashMap, O(1)):");
        System.out.println("  NovaStar: " + reg.getScore("NovaStar"));
        System.out.println("  GhostPlayer: " + reg.getScore("GhostPlayer") + " (немає такого)");

        System.out.println();
        System.out.println("Повний рейтинг:");
        int i = 1;
        for (Map.Entry<Integer, String> e : reg.getRanked().entrySet()) {
            System.out.println("  #" + i + " | " + e.getValue() + " - " + e.getKey());
            i++;
        }

        System.out.println();
        System.out.println("firstEntry: " + reg.firstEntry());
        System.out.println("lastEntry: " + reg.lastEntry());

        System.out.println();
        System.out.println("Топ-3:");
        reg.printTopPlayers(3);

        System.out.println();
        System.out.println("Діапазон [2300..1800]:");
        Map<Integer, String> range = reg.getPlayersInScoreRange(2300, 1800);
        System.out.println("  " + range + " (" + range.size() + " гравців)");

        System.out.println();
        System.out.println("Перевірка null-ключа в TreeMap:");
        try {
            reg.getRanked().put(null, "Test");
        } catch (NullPointerException e) {
            System.out.println("  NullPointerException - TreeMap не дозволяє null-ключі "
                    + "(потрібен compareTo)");
        }

        System.out.println();
        System.out.println("Перевірка захисної копії:");
        Map<String, Integer> snapshot = reg.getScoresSnapshot();
        snapshot.put("HACKER", 99999);
        System.out.println("  Спробували додати HACKER через snapshot");
        System.out.println("  getScore(HACKER) = " + reg.getScore("HACKER"));
        System.out.println("  Розмір реєстру: " + reg.size() + " (копія спрацювала)");
    }
}

//у мене не вийшло додати з допомогою Вашого тутору, помилуйте(((((