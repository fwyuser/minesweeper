import java.util.Scanner;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("=== 欢迎来到扫雷游戏 ===");
        
        // 用户登录或注册
        User user = loginOrRegister(scanner);
        
        // 显示主菜单
        showMainMenu(scanner, user);
        
        scanner.close();
    }
    
    private static User loginOrRegister(Scanner scanner) {
        UserManager userManager = new UserManager();
        while (true) {
            System.out.println("1. 登录");
            System.out.println("2. 注册");
            System.out.print("请选择: ");
            int choice = scanner.nextInt();
            scanner.nextLine(); // 消费换行符
            
            System.out.print("请输入用户名: ");
            String username = scanner.nextLine();
            
            if (choice == 1) {
                User user = userManager.login(username);
                if (user != null) {
                    System.out.println("登录成功！欢迎回来，" + username + "！");
                    return user;
                } else {
                    System.out.println("用户不存在，请先注册。");
                }
            } else if (choice == 2) {
                User user = userManager.register(username);
                if (user != null) {
                    System.out.println("注册成功！欢迎，" + username + "！");
                    return user;
                } else {
                    System.out.println("注册失败，用户名已存在。");
                }
            }
        }
    }
    
    private static void showMainMenu(Scanner scanner, User user) {
        while (true) {
            System.out.println("\n=== 游戏菜单 ===");
            System.out.println("1. 开始图形界面游戏");
            System.out.println("2. 查看排名");
            System.out.println("3. 退出游戏");
            System.out.print("请选择: ");
            int choice = scanner.nextInt();
            
            switch (choice) {
                case 1:
                    startGuiGame(user);
                    break;
                case 2:
                    RankingManager.showRanking();
                    break;
                case 3:
                    System.out.println("感谢游玩，再见！");
                    return;
                default:
                    System.out.println("输入有误，请重新选择。");
            }
        }
    }
    
    // 启动图形界面游戏
    private static void startGuiGame(User user) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                MineSweeperGUI.showDifficultyDialog(user);
            }
        });
    }
    
    // 保留命令行版本的启动方法（可选）
    private static void startGame(Scanner scanner, User user) {
        System.out.println("\n=== 选择难度 ===");
        System.out.println("1. 简单 (9x9, 10个地雷)");
        System.out.println("2. 中等 (16x16, 40个地雷)");
        System.out.println("3. 困难 (16x30, 99个地雷)");
        System.out.print("请选择: ");
        int difficulty = scanner.nextInt();
        
        Game game;
        switch (difficulty) {
            case 1:
                game = new Game(9, 9, 10);
                break;
            case 2:
                game = new Game(16, 16, 40);
                break;
            case 3:
                game = new Game(16, 30, 99);
                break;
            default:
                System.out.println("难度选择有误，默认使用简单模式。");
                game = new Game(9, 9, 10);
        }
        
        game.startGame(scanner, user);
    }
}