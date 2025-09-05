public class Cell {
    private boolean hasMine;
    private boolean isRevealed;
    private boolean isFlagged;
    private int adjacentMines;
    
    public Cell() {
        this.hasMine = false;
        this.isRevealed = false;
        this.isFlagged = false;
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
    
    public boolean isFlagged() {
        return isFlagged;
    }
    
    public void toggleFlag() {
        this.isFlagged = !this.isFlagged;
    }
    
    public int getAdjacentMines() {
        return adjacentMines;
    }
    
    public void incrementAdjacentMines() {
        this.adjacentMines++;
    }
    
    @Override
    public String toString() {
        if (isFlagged) {
            return "F";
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