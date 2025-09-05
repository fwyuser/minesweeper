import java.util.Random;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicInteger;

public class Game {
    private int rows;
    private int cols;
    private int mineCount;
    private Cell[][] board;
    private boolean gameOver;
    private boolean gameWon;
    private int revealedCells;
    private long startTime;
    private String difficulty;
    private AtomicInteger flaggedCells;
    
    public Game(int rows, int cols, int mineCount) {
        this.rows = rows;
        this.cols = cols;
        this.mineCount = mineCount;
        this.board = new Cell[rows][cols];
        this.gameOver = false;
        this.gameWon = false;
        this.revealedCells = 0;
        this.flaggedCells = new AtomicInteger(0);
        
        // 设置难度名称
        if (rows == 9 && cols == 9) {
            difficulty = "简单";
        } else if (rows == 16 && cols == 16) {
            difficulty = "中等";
        } else if (rows == 16 && cols == 30) {
            difficulty = "困难";
        } else if (rows == 24 && cols == 30) {
            difficulty = "专家";
        }
        
        // 初始化棋盘
        initializeBoard();
    }
    
    // 公共方法供GUI使用
    public int getRows() {
        return rows;
    }
    
    public int getCols() {
        return cols;
    }
    
    public int getMineCount() {
        return mineCount;
    }
    
    public Cell getCell(int row, int col) {
        if (isValidCell(row, col)) {
            return board[row][col];
        }
        return null;
    }
    
    public boolean isGameOver() {
        return gameOver;
    }
    
    public boolean isGameWon() {
        return gameWon;
    }
    
    public boolean isCellRevealed(int row, int col) {
        if (isValidCell(row, col)) {
            return board[row][col].isRevealed();
        }
        return false;
    }
    
    public int getFlaggedCellsCount() {
        return flaggedCells.get();
    }
    
    public String getDifficulty() {
        return difficulty;
    }
    
    // 公开放置地雷的方法
    public void placeMines(int firstRow, int firstCol) {
        Random random = new Random();
        int minesPlaced = 0;
        
        while (minesPlaced < mineCount) {
            int row = random.nextInt(rows);
            int col = random.nextInt(cols);
            
            // 确保不在第一次点击的位置或其周围放置地雷
            if (!board[row][col].hasMine() && 
                !(Math.abs(row - firstRow) <= 1 && Math.abs(col - firstCol) <= 1)) {
                board[row][col].setMine();
                minesPlaced++;
                
                // 更新周围格子的相邻地雷数
                updateAdjacentMines(row, col);
            }
        }
    }
    
    // 公开切换标记的方法
    public void toggleFlag(int row, int col) {
        if (isValidCell(row, col) && !board[row][col].isRevealed()) {
            // 记录之前的状态
            boolean wasMarkedAsMine = board[row][col].getMarkingState() == Cell.MarkingState.MINE;
            
            // 切换标记
            board[row][col].toggleFlag();
            
            // 更新已标记格子计数
            boolean isNowMarkedAsMine = board[row][col].getMarkingState() == Cell.MarkingState.MINE;
            
            if (wasMarkedAsMine && !isNowMarkedAsMine) {
                flaggedCells.decrementAndGet();
            } else if (!wasMarkedAsMine && isNowMarkedAsMine) {
                flaggedCells.incrementAndGet();
            }
        }
    }
    
    // 公开揭示单元格的方法
    public void revealCell(int row, int col) {
        if (!isValidCell(row, col) || board[row][col].isRevealed() || board[row][col].isMarked()) {
            return;
        }
        
        board[row][col].reveal();
        revealedCells++;
        
        // 如果点击到地雷，游戏结束
        if (board[row][col].hasMine()) {
            gameOver = true;
            return;
        }
        
        // 如果是空白格子，递归揭示周围格子
        if (board[row][col].getAdjacentMines() == 0) {
            for (int i = -1; i <= 1; i++) {
                for (int j = -1; j <= 1; j++) {
                    revealCell(row + i, col + j);
                }
            }
        }
        
        // 检查是否获胜
        checkWinCondition();
    }
    
    // 公开显示所有地雷的方法（游戏结束时使用）
    public void revealAllMines() {
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (board[i][j].hasMine()) {
                    board[i][j].reveal();
                }
            }
        }
    }
    
    // 公开检查游戏是否可以开始的方法（第一次点击）
    public boolean isFirstMove() {
        return revealedCells == 0;
    }
    
    // 公开开始游戏的方法（记录开始时间）
    public void startGameTimer() {
        this.startTime = System.currentTimeMillis();
    }
    
    // 公开获取游戏用时的方法
    public long getGameTime() {
        if (startTime == 0) {
            return 0;
        }
        return (System.currentTimeMillis() - startTime) / 1000;
    }
    
    // 公开检查位置是否有效的方法
    public boolean isValidCell(int row, int col) {
        return row >= 0 && row < rows && col >= 0 && col < cols;
    }
    

    
    private void initializeBoard() {
        // 创建所有格子
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                board[i][j] = new Cell();
            }
        }
    }
    

    
    private void updateAdjacentMines(int row, int col) {
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                int newRow = row + i;
                int newCol = col + j;
                
                if (isValidCell(newRow, newCol) && !board[newRow][newCol].hasMine()) {
                    board[newRow][newCol].incrementAdjacentMines();
                }
            }
        }
    }
    

    
    private void printBoard() {
        System.out.println("  " + difficulty + "模式 (" + rows + "x" + cols + ", " + mineCount + "个地雷)");
        System.out.println("  时间: " + getElapsedTime() + "秒");
        
        // 打印列坐标
        System.out.print("  ");
        for (int j = 0; j < cols; j++) {
            System.out.print(j + " ");
        }
        System.out.println();
        
        // 打印棋盘
        for (int i = 0; i < rows; i++) {
            System.out.print(i + " ");
            for (int j = 0; j < cols; j++) {
                System.out.print(board[i][j] + " ");
            }
            System.out.println();
        }
        
        System.out.println("操作说明: 输入 'r 行 列' 揭示格子，输入 'f 行 列' 循环切换标记状态(无标记->地雷(!)->疑问(?)->无标记)，输入 'q' 退出游戏");
    }
    
    private long getElapsedTime() {
        if (startTime == 0) {
            return 0;
        }
        return (System.currentTimeMillis() - startTime) / 1000;
    }
    

    
    private void checkWinCondition() {
        int totalCells = rows * cols;
        int safeCells = totalCells - mineCount;
        
        if (revealedCells == safeCells) {
            gameWon = true;
            gameOver = true;
        }
    }
    

    
    public void startGame(Scanner scanner) {
        boolean firstMove = true;
        
        while (!gameOver) {
            printBoard();
            
            System.out.print("请输入操作: ");
            String input = scanner.nextLine().trim();
            
            if (input.equalsIgnoreCase("q")) {
                System.out.println("游戏已退出。");
                return;
            }
            
            String[] parts = input.split(" ");
            if (parts.length < 3) {
                System.out.println("输入格式错误，请重新输入。");
                continue;
            }
            
            String action = parts[0].toLowerCase();
            int row, col;
            try {
                row = Integer.parseInt(parts[1]);
                col = Integer.parseInt(parts[2]);
            } catch (NumberFormatException e) {
                System.out.println("行列坐标必须是数字，请重新输入。");
                continue;
            }
            
            if (!isValidCell(row, col)) {
                System.out.println("行列坐标超出范围，请重新输入。");
                continue;
            }
            
            if (action.equals("r")) {
                // 第一次点击时放置地雷
                if (firstMove) {
                    placeMines(row, col);
                    firstMove = false;
                    startTime = System.currentTimeMillis();
                }
                
                revealCell(row, col);
            } else if (action.equals("f")) {
                // 标记/取消标记地雷
                board[row][col].toggleFlag();
            } else {
                System.out.println("无效的操作，请重新输入。");
            }
        }
        
        // 游戏结束后显示最终棋盘
        printBoard();
        
        if (gameWon) {
            long totalTime = getElapsedTime();
            System.out.println("恭喜你赢了！用时: " + totalTime + "秒");
        } else {
            System.out.println("很遗憾，你踩到地雷了！游戏结束。");
            revealAllMines();
            printBoard();
        }
    }
    
    // 重载startGame方法，包含用户参数用于保存排名
    public void startGame(Scanner scanner, User user) {
        boolean firstMove = true;
        
        while (!gameOver) {
            printBoard();
            
            System.out.print("请输入操作: ");
            String input = scanner.nextLine().trim();
            
            if (input.equalsIgnoreCase("q")) {
                System.out.println("游戏已退出。");
                return;
            }
            
            String[] parts = input.split(" ");
            if (parts.length < 3) {
                System.out.println("输入格式错误，请重新输入。");
                continue;
            }
            
            String action = parts[0].toLowerCase();
            int row, col;
            try {
                row = Integer.parseInt(parts[1]);
                col = Integer.parseInt(parts[2]);
            } catch (NumberFormatException e) {
                System.out.println("行列坐标必须是数字，请重新输入。");
                continue;
            }
            
            if (!isValidCell(row, col)) {
                System.out.println("行列坐标超出范围，请重新输入。");
                continue;
            }
            
            if (action.equals("r")) {
                // 第一次点击时放置地雷
                if (firstMove) {
                    placeMines(row, col);
                    firstMove = false;
                    startTime = System.currentTimeMillis();
                }
                
                revealCell(row, col);
            } else if (action.equals("f")) {
                // 标记/取消标记地雷
                board[row][col].toggleFlag();
            } else {
                System.out.println("无效的操作，请重新输入。");
            }
        }
        
        // 游戏结束后显示最终棋盘
        printBoard();
        
        if (gameWon) {
            long totalTime = getElapsedTime();
            System.out.println("恭喜你赢了！用时: " + totalTime + "秒");
            // 保存排名
            RankingManager.saveRanking(user, difficulty, totalTime);
        } else {
            System.out.println("很遗憾，你踩到地雷了！游戏结束。");
            revealAllMines();
            printBoard();
        }
    }
}