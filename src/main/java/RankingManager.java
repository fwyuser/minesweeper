import java.io.*;
import java.util.*;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class RankingManager {
    private static final String RANKING_FILE = "ranking.txt";
    private static List<Ranking> rankings;
    
    static {
        rankings = loadRankings();
    }
    
    private static List<Ranking> loadRankings() {
        List<Ranking> rankingList = new ArrayList<>();
        File file = new File(RANKING_FILE);
        
        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                System.out.println("创建排名文件失败: " + e.getMessage());
            }
            return rankingList;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    String[] parts = line.split("\\t");
                    if (parts.length >= 3) {
                        String username = parts[0];
                        String difficulty = parts[1];
                        long timeSeconds = Long.parseLong(parts[2]);
                        rankingList.add(new Ranking(username, difficulty, timeSeconds));
                    }
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("读取排名文件失败: " + e.getMessage());
        }
        
        return rankingList;
    }
    
    public static void saveRanking(User user, String difficulty, long timeSeconds) {
        Ranking newRanking = new Ranking(user.getUsername(), difficulty, timeSeconds);
        rankings.add(newRanking);
        Collections.sort(rankings);
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(RANKING_FILE))) {
            for (Ranking ranking : rankings) {
                writer.write(ranking.getUsername() + "\t" + ranking.getDifficulty() + "\t" + ranking.getTimeSeconds());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("保存排名文件失败: " + e.getMessage());
        }
    }
    
    public static void showRanking() {
        System.out.println("\n=== 游戏排名 ===");
        System.out.println("用户名\t难度\t用时");
        
        Map<String, List<Ranking>> rankingsByDifficulty = new LinkedHashMap<>();
        rankingsByDifficulty.put("简单", new ArrayList<>());
        rankingsByDifficulty.put("中等", new ArrayList<>());
        rankingsByDifficulty.put("困难", new ArrayList<>());
        
        for (Ranking ranking : rankings) {
            if (rankingsByDifficulty.containsKey(ranking.getDifficulty())) {
                rankingsByDifficulty.get(ranking.getDifficulty()).add(ranking);
            }
        }
        
        for (Map.Entry<String, List<Ranking>> entry : rankingsByDifficulty.entrySet()) {
            System.out.println("\n" + entry.getKey() + "难度排名:");
            List<Ranking> difficultyRankings = entry.getValue();
            Collections.sort(difficultyRankings);
            
            if (difficultyRankings.isEmpty()) {
                System.out.println("暂无记录");
            } else {
                for (int i = 0; i < Math.min(10, difficultyRankings.size()); i++) {
                    Ranking ranking = difficultyRankings.get(i);
                    long minutes = ranking.getTimeSeconds() / 60;
                    long seconds = ranking.getTimeSeconds() % 60;
                    System.out.printf("%d. %s\t%02d:%02d\n", 
                            (i + 1), ranking.getUsername(), minutes, seconds);
                }
            }
        }
    }
    
    // 显示图形界面的排行榜对话框
    public static void showRankingDialog(JFrame parent) {
        JDialog dialog = new JDialog(parent, "游戏排行榜", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(parent);
        
        // 创建选项卡面板
        JTabbedPane tabbedPane = new JTabbedPane();
        
        // 获取不同难度的排名
        Map<String, List<Ranking>> rankingsByDifficulty = new LinkedHashMap<>();
        rankingsByDifficulty.put("简单", new ArrayList<>());
        rankingsByDifficulty.put("中等", new ArrayList<>());
        rankingsByDifficulty.put("困难", new ArrayList<>());
        
        for (Ranking ranking : rankings) {
            if (rankingsByDifficulty.containsKey(ranking.getDifficulty())) {
                rankingsByDifficulty.get(ranking.getDifficulty()).add(ranking);
            }
        }
        
        // 为每个难度创建一个选项卡
        for (Map.Entry<String, List<Ranking>> entry : rankingsByDifficulty.entrySet()) {
            String difficulty = entry.getKey();
            List<Ranking> difficultyRankings = entry.getValue();
            Collections.sort(difficultyRankings);
            
            JTextArea textArea = new JTextArea();
            textArea.setEditable(false);
            textArea.setFont(new Font("宋体", Font.PLAIN, 16));
            
            if (difficultyRankings.isEmpty()) {
                textArea.append("暂无记录\n");
            } else {
                textArea.append("排名\t用户名\t用时\n");
                textArea.append("--------------------------------\n");
                
                for (int i = 0; i < Math.min(10, difficultyRankings.size()); i++) {
                    Ranking ranking = difficultyRankings.get(i);
                    long minutes = ranking.getTimeSeconds() / 60;
                    long seconds = ranking.getTimeSeconds() % 60;
                    textArea.append(String.format("%d\t%s\t%02d:%02d\n",
                            (i + 1), ranking.getUsername(), minutes, seconds));
                }
            }
            
            JScrollPane scrollPane = new JScrollPane(textArea);
            tabbedPane.addTab(difficulty + "难度", scrollPane);
        }
        
        dialog.add(tabbedPane);
        dialog.setVisible(true);
    }
    
    // 获取指定难度的排行榜文本（供MineSweeperGUI使用）
    public static String getRankings(String difficulty) {
        StringBuilder sb = new StringBuilder();
        List<Ranking> difficultyRankings = new ArrayList<>();
        
        for (Ranking ranking : rankings) {
            if (ranking.getDifficulty().equals(difficulty)) {
                difficultyRankings.add(ranking);
            }
        }
        
        Collections.sort(difficultyRankings);
        
        if (difficultyRankings.isEmpty()) {
            sb.append("暂无记录\n");
        } else {
            sb.append("排名\t用户名\t用时\n");
            sb.append("------------------------\n");
            
            for (int i = 0; i < Math.min(10, difficultyRankings.size()); i++) {
                Ranking ranking = difficultyRankings.get(i);
                long minutes = ranking.getTimeSeconds() / 60;
                long seconds = ranking.getTimeSeconds() % 60;
                sb.append(String.format("%d\t%s\t%02d:%02d\n", 
                        (i + 1), ranking.getUsername(), minutes, seconds));
            }
        }
        
        return sb.toString();
    }
}