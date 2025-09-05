public class Cell {
    private boolean hasMine;
    private boolean isRevealed;
    private MarkingState markingState;
    private int adjacentMines;
    
    // 标记状态枚举
    public enum MarkingState {
        NONE,        // 无标记
        MINE,        // 标记为地雷 (!)
        QUESTION     // 标记为疑问 (?) 
    }
    
    public Cell() {
        this.hasMine = false;
        this.isRevealed = false;
        this.markingState = MarkingState.NONE;
        this.adjacentMines = 0;
    }
    
    public boolean hasMine() {
        return hasMine;
    }
    
    public void setMine() {
        this.hasMine = true;
    }
    
    public boolean isRevealed() {
        return isRevealed;
    }
    
    public void reveal() {
        this.isRevealed = true;
    }
    
    public boolean isMarked() {
        return markingState != MarkingState.NONE;
    }
    
    public MarkingState getMarkingState() {
        return markingState;
    }
    
    public void toggleFlag() {
        // 循环切换标记状态: 无标记 -> 地雷标记 -> 疑问标记 -> 无标记
        switch (markingState) {
            case NONE:
                markingState = MarkingState.MINE;
                break;
            case MINE:
                markingState = MarkingState.QUESTION;
                break;
            case QUESTION:
                markingState = MarkingState.NONE;
                break;
        }
    }
    
    public int getAdjacentMines() {
        return adjacentMines;
    }
    
    public void incrementAdjacentMines() {
        this.adjacentMines++;
    }
    
    @Override
    public String toString() {
        if (markingState == MarkingState.MINE) {
            return "!";
        } else if (markingState == MarkingState.QUESTION) {
            return "?";
        }
        if (!isRevealed) {
            return "*";
        }
        if (hasMine) {
            return "M";
        }
        return adjacentMines > 0 ? String.valueOf(adjacentMines) : " ";
    }
}