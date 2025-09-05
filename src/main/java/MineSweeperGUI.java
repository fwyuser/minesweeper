import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;
import javax.swing.UIManager;

public class MineSweeperGUI extends JFrame {
    private Game game;
    private JButton[][] buttons;
    private JLabel statusLabel;
    private JLabel timeLabel;
    private JLabel mineCountLabel;
    private Timer timer;
    private int secondsPassed;
    private User currentUser;
    private boolean firstClick;
    private boolean markMode; // 标记模式状态
    
    public MineSweeperGUI(User user, int rows, int cols, int mines) {
        this.currentUser = user;
        this.game = new Game(rows, cols, mines);
        this.buttons = new JButton[rows][cols];
        this.firstClick = true;
        this.secondsPassed = 0;
        
        initializeUI();
    }
    
    private void initializeUI() {
        setTitle("扫雷游戏 - " + game.getDifficulty() + "模式 - " + currentUser.getUsername());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        
        // 创建菜单栏
        JMenuBar menuBar = new JMenuBar();
        JMenu gameMenu = new JMenu("游戏");
        gameMenu.setFont(new Font("宋体", Font.PLAIN, 16));
        JMenuItem newGameItem = new JMenuItem("新游戏");
        newGameItem.setFont(new Font("宋体", Font.PLAIN, 16));
        JMenuItem rankingItem = new JMenuItem("查看排名");
        rankingItem.setFont(new Font("宋体", Font.PLAIN, 16));
        JMenuItem exitItem = new JMenuItem("退出");
        exitItem.setFont(new Font("宋体", Font.PLAIN, 16));
        
        newGameItem.addActionListener(e -> startNewGame());
        rankingItem.addActionListener(e -> RankingManager.showRankingDialog(this));
        exitItem.addActionListener(e -> dispose());
        
        gameMenu.add(newGameItem);
        gameMenu.add(rankingItem);
        gameMenu.addSeparator();
        gameMenu.add(exitItem);
        menuBar.add(gameMenu);
        setJMenuBar(menuBar);
        
        // 创建状态栏
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusLabel = new JLabel("状态: 准备开始");
        statusLabel.setFont(new Font("宋体", Font.PLAIN, 16));
        timeLabel = new JLabel("时间: 0秒");
        timeLabel.setFont(new Font("宋体", Font.PLAIN, 16));
        mineCountLabel = new JLabel("剩余地雷: " + game.getMineCount());
        mineCountLabel.setFont(new Font("宋体", Font.PLAIN, 16));
        JButton restartButton = new JButton("重玩");
        restartButton.setFont(new Font("宋体", Font.PLAIN, 16));
        restartButton.addActionListener(e -> startNewGame());

        JButton markButton = new JButton("标记模式");
        markButton.setFont(new Font("宋体", Font.PLAIN, 16));
        markButton.addActionListener(e -> {
            // 切换标记模式状态
            markMode = !markMode;
            if (markMode) {
                markButton.setText("标记模式(开启)");
                markButton.setBackground(Color.GREEN);
                statusLabel.setText("状态: 标记模式");
            } else {
                markButton.setText("标记模式");
                // 恢复默认按钮外观，不设置为null
                markButton.setBackground(UIManager.getColor("Button.background"));
                statusLabel.setText("状态: 游戏进行中 提示: 右键标记");
            }
        });

        statusPanel.add(statusLabel);
        statusPanel.add(Box.createHorizontalStrut(20));
        statusPanel.add(restartButton);
        statusPanel.add(Box.createHorizontalStrut(40));
        statusPanel.add(markButton);
        statusPanel.add(Box.createHorizontalStrut(40));
        statusPanel.add(timeLabel);
        statusPanel.add(Box.createHorizontalStrut(40));
        statusPanel.add(mineCountLabel);

        add(statusPanel, BorderLayout.NORTH);
        
        // 创建游戏面板
        JPanel gamePanel = new JPanel(new GridLayout(game.getRows(), game.getCols()));
        initializeButtons(gamePanel);
        
        add(gamePanel, BorderLayout.CENTER);
        
        // 创建计时器
        timer = new Timer(1000, e -> updateTime());
        
        setSize(600, 600);
        setLocationRelativeTo(null); // 居中显示
    }
    
    private void initializeButtons(JPanel gamePanel) {
        for (int i = 0; i < game.getRows(); i++) {
            for (int j = 0; j < game.getCols(); j++) {
                final int row = i;
                final int col = j;
                
                buttons[i][j] = new JButton();
                buttons[i][j].setPreferredSize(new Dimension(30, 30));
                buttons[i][j].setMargin(new Insets(0, 0, 0, 0));
                buttons[i][j].setFont(new Font("宋体", Font.BOLD, 14));
                
                // 添加鼠标监听器
                buttons[i][j].addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    handleLeftClick(row, col);
                } else if (SwingUtilities.isRightMouseButton(e)) {
                    handleRightClick(row, col);
                }
            }
            
            @Override
            public void mouseEntered(MouseEvent e) {
                // 在标记模式下，鼠标悬停时显示不同的光标或背景
                if (markMode && !game.isGameOver() && !game.isCellRevealed(row, col)) {
                    buttons[row][col].setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                }
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                // 恢复默认光标
                buttons[row][col].setCursor(Cursor.getDefaultCursor());
            }
        });
                
                gamePanel.add(buttons[i][j]);
            }
        }
    }
    
    private void handleLeftClick(int row, int col) {
        // 游戏已经结束，不响应点击
        if (game.isGameOver()) {
            return;
        }
        
        // 第一次点击时放置地雷并启动计时器
        if (firstClick) {
            game.placeMines(row, col);
            game.startGameTimer(); // 使用Game类的计时器启动方法
            firstClick = false;
            timer.start();
            if (!markMode) {
                statusLabel.setText("状态: 游戏进行中");
            }
        }
        
        // 在标记模式下，左键点击也执行标记操作
        if (markMode) {
            game.toggleFlag(row, col);
        } else {
            // 揭示格子
            game.revealCell(row, col);
        }
        updateBoard();
        
        // 检查游戏状态
        if (game.isGameOver()) {
            timer.stop();
            
            if (game.isGameWon()) {
                statusLabel.setText("状态: 恭喜你赢了！");
                RankingManager.saveRanking(currentUser, game.getDifficulty(), (int)game.getGameTime()); // 使用Game类的时间获取方法
                JOptionPane.showMessageDialog(this, "恭喜你赢了！用时: " + game.getGameTime() + "秒", 
                        "游戏结束", JOptionPane.INFORMATION_MESSAGE);
            } else {
                statusLabel.setText("状态: 游戏结束");
                revealAllMines();
                JOptionPane.showMessageDialog(this, "很遗憾，你踩到地雷了！", 
                        "游戏结束", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void handleRightClick(int row, int col) {
        // 游戏已经结束或格子已揭示，不响应右键点击
        if (game.isGameOver() || game.isCellRevealed(row, col)) {
            return;
        }
        
        // 标记或取消标记地雷
        game.toggleFlag(row, col);
        updateBoard();
        
        // 更新剩余地雷数
        int flaggedCells = game.getFlaggedCellsCount();
        int remainingMines = game.getMineCount() - flaggedCells;
        mineCountLabel.setText("剩余地雷: " + remainingMines);
        
        // 检查是否通过标记所有地雷而获胜
        if (game.isGameWon()) {
            timer.stop();
            statusLabel.setText("状态: 恭喜你赢了！");
            RankingManager.saveRanking(currentUser, game.getDifficulty(), (int)game.getGameTime());
            JOptionPane.showMessageDialog(this, "恭喜你赢了！用时: " + game.getGameTime() + "秒", 
                    "游戏结束", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void updateBoard() {
        for (int i = 0; i < game.getRows(); i++) {
            for (int j = 0; j < game.getCols(); j++) {
                Cell cell = game.getCell(i, j);
                
                if (cell.getMarkingState() == Cell.MarkingState.MINE) {
                    buttons[i][j].setText("!");
                    buttons[i][j].setBackground(Color.YELLOW);
                    continue;
                } else if (cell.getMarkingState() == Cell.MarkingState.QUESTION) {
                    buttons[i][j].setText("?");
                    buttons[i][j].setBackground(Color.LIGHT_GRAY);
                    continue;
                }
                
                if (cell.isRevealed()) {
                    buttons[i][j].setEnabled(false);
                    buttons[i][j].setBackground(Color.LIGHT_GRAY);
                    
                    if (cell.hasMine()) {
                        buttons[i][j].setText("M");
                        buttons[i][j].setBackground(Color.RED);
                    } else if (cell.getAdjacentMines() > 0) {
                        buttons[i][j].setText(String.valueOf(cell.getAdjacentMines()));
                        // 设置不同数字的颜色
                        setNumberColor(buttons[i][j], cell.getAdjacentMines());
                    }
                } else {
                    // 重置未揭示格子的状态
                    buttons[i][j].setText("");
                    buttons[i][j].setBackground(null);
                    buttons[i][j].setEnabled(true);
                }
            }
        }
    }
    
    private void setNumberColor(JButton button, int number) {
        switch (number) {
            case 1: button.setForeground(Color.BLUE); break;
            case 2: button.setForeground(Color.GREEN); break;
            case 3: button.setForeground(Color.RED); break;
            case 4: button.setForeground(Color.MAGENTA); break;
            case 5: button.setForeground(Color.ORANGE); break;
            case 6: button.setForeground(Color.CYAN); break;
            case 7: button.setForeground(Color.BLACK); break;
            case 8: button.setForeground(Color.GRAY); break;
        }
    }
    
    private void revealAllMines() {
        for (int i = 0; i < game.getRows(); i++) {
            for (int j = 0; j < game.getCols(); j++) {
                Cell cell = game.getCell(i, j);
                
                if (cell.hasMine()) {
                    buttons[i][j].setText("M");
                    buttons[i][j].setBackground(Color.RED);
                    buttons[i][j].setEnabled(false);
                }
                // 显示错误标记
                else if (cell.getMarkingState() == Cell.MarkingState.MINE) {
                    buttons[i][j].setText("X");
                    buttons[i][j].setBackground(Color.PINK);
                    buttons[i][j].setEnabled(false);
                }
            }
        }
    }
    
    private void updateTime() {
        secondsPassed++;
        timeLabel.setText("时间: " + secondsPassed + "秒");
    }
    
    private void startNewGame() {
        dispose(); // 关闭当前窗口
        // 创建新的游戏窗口
        SwingUtilities.invokeLater(() -> {
            MineSweeperGUI newGame = new MineSweeperGUI(currentUser, 
                    game.getRows(), game.getCols(), game.getMineCount());
            newGame.setVisible(true);
        });
    }
    
    // 显示难度选择对话框
    public static void showDifficultyDialog(User user) {
        JDialog dialog = new JDialog();
        dialog.setTitle("选择难度");
        dialog.setModal(true);
        dialog.setSize(500, 500);
        dialog.setLocationRelativeTo(null);
        
        JPanel panel = new JPanel(new GridLayout(4, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel label = new JLabel("请选择游戏难度：");
        label.setFont(new Font("宋体", Font.BOLD, 16));
        JButton easyButton = new JButton("简单 (9x9, 10个地雷)");
        easyButton.setFont(new Font("宋体", Font.PLAIN, 16));
        JButton mediumButton = new JButton("中等 (16x16, 40个地雷)");
        mediumButton.setFont(new Font("宋体", Font.PLAIN, 16));
        JButton hardButton = new JButton("困难 (16x30, 99个地雷)");
        hardButton.setFont(new Font("宋体", Font.PLAIN, 16));
        JButton expertButton = new JButton("专家 (24x30, 170个地雷)");
        expertButton.setFont(new Font("宋体", Font.PLAIN, 16));
        
        easyButton.addActionListener(e -> {
            dialog.dispose();
            MineSweeperGUI game = new MineSweeperGUI(user, 9, 9, 10);
            game.setVisible(true);
        });
        
        mediumButton.addActionListener(e -> {
            dialog.dispose();
            MineSweeperGUI game = new MineSweeperGUI(user, 16, 16, 40);
            game.setVisible(true);
        });
        
        hardButton.addActionListener(e -> {
            dialog.dispose();
            MineSweeperGUI game = new MineSweeperGUI(user, 16, 30, 99);
            game.setVisible(true);
        });
        
        expertButton.addActionListener(e -> {
            dialog.dispose();
            MineSweeperGUI game = new MineSweeperGUI(user, 24, 30, 170);
            game.setVisible(true);
        });
        
        panel.add(label);
        panel.add(easyButton);
        panel.add(mediumButton);
        panel.add(hardButton);
        panel.add(expertButton);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
}