import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class UserManager {
    private static final String USER_FILE = "users.txt";
    private List<User> users;
    
    public UserManager() {
        users = loadUsers();
    }
    
    private List<User> loadUsers() {
        List<User> userList = new ArrayList<>();
        File file = new File(USER_FILE);
        
        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                System.out.println("创建用户文件失败: " + e.getMessage());
            }
            return userList;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    userList.add(new User(line.trim()));
                }
            }
        } catch (IOException e) {
            System.out.println("读取用户文件失败: " + e.getMessage());
        }
        
        return userList;
    }
    
    private void saveUsers() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(USER_FILE))) {
            for (User user : users) {
                writer.write(user.getUsername());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("保存用户文件失败: " + e.getMessage());
        }
    }
    
    public User login(String username) {
        for (User user : users) {
            if (user.getUsername().equals(username)) {
                return user;
            }
        }
        return null;
    }
    
    public User register(String username) {
        if (login(username) != null) {
            return null;
        }
        
        User newUser = new User(username);
        users.add(newUser);
        saveUsers();
        return newUser;
    }
}