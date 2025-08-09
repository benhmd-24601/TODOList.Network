// server/data/UserStorage.java
package server.data;

import server.utils.JsonUtil;
import server.models.User;
import server.utils.PasswordUtil;
import com.google.gson.reflect.TypeToken;

import java.io.File;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class UserStorage {
    private static final String FILE = "users.json";
    private static final Object SAVE_LOCK = new Object();
    private static Map<String, User> users = new ConcurrentHashMap<>();

    static { load(); }

    public static void load() {
        File f = new File(FILE);
        if (f.exists()) {
            Map<String, User> loaded = JsonUtil.readJsonFile(FILE,
                    new TypeToken<Map<String, User>>() {}.getType());
            if (loaded != null) users = new ConcurrentHashMap<>(loaded);
        }
    }

    public static void save() {
        synchronized (SAVE_LOCK) {
            JsonUtil.writeJsonFile(FILE, users);
        }
    }

    public static boolean register(String username, String password) {
        if (users.containsKey(username)) return false;
        String salt = PasswordUtil.generateSalt();
        String hashed = PasswordUtil.hashPassword(password, salt);
        users.put(username, new User(username, hashed, salt));
        save();
        return true;
    }

    public static boolean login(String username, String password) {
        User user = users.get(username);
        if (user == null) return false;
        String hashed = PasswordUtil.hashPassword(password, user.getSalt());
        return user.getHashedPassword().equals(hashed);
    }
}
