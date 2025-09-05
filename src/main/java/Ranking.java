public class Ranking implements Comparable<Ranking> {
    private String username;
    private String difficulty;
    private long timeSeconds;
    
    public Ranking(String username, String difficulty, long timeSeconds) {
        this.username = username;
        this.difficulty = difficulty;
        this.timeSeconds = timeSeconds;
    }
    
    public String getUsername() {
        return username;
    }
    
    public String getDifficulty() {
        return difficulty;
    }
    
    public long getTimeSeconds() {
        return timeSeconds;
    }
    
    @Override
    public int compareTo(Ranking other) {
        // 首先按难度排序，然后按时间排序
        int difficultyCompare = this.difficulty.compareTo(other.difficulty);
        if (difficultyCompare != 0) {
            return difficultyCompare;
        }
        return Long.compare(this.timeSeconds, other.timeSeconds);
    }
    
    @Override
    public String toString() {
        long minutes = timeSeconds / 60;
        long seconds = timeSeconds % 60;
        return String.format("%s\t%s\t%02d:%02d", username, difficulty, minutes, seconds);
    }
}