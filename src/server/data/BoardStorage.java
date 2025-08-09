package server.data;

import server.models.Board;
import server.models.Task;
import server.utils.JsonUtil;
import com.google.gson.reflect.TypeToken;

import java.io.File;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class BoardStorage {
    private static final String FILE = "boards.json";
    private static final Object SAVE_LOCK = new Object();

    private static Map<String, Board> boards = new ConcurrentHashMap<>();

    static { load(); }

    public static void load() {
        File f = new File(FILE);
        if (f.exists()) {
            Map<String, Board> loaded = JsonUtil.readJsonFile(FILE,
                    new TypeToken<Map<String, Board>>() {}.getType());
            if (loaded != null) boards = new ConcurrentHashMap<>(loaded);
        }
    }

    public static void save() {
        synchronized (SAVE_LOCK) {
            JsonUtil.writeJsonFile(FILE, boards);
        }
    }

    public static Board createBoard(String name, String owner) {
        Board b = new Board(name, owner);
        boards.put(b.getId(), b);
        save();
        return b;
    }

    public static List<Board> listBoardsFor(String username) {
        List<Board> res = new ArrayList<>();
        for (Board b : boards.values()) {
            if (b.getMembers().contains(username)) res.add(b);
        }
        return res;
    }

    public static Board get(String id) { return boards.get(id); }

    public static boolean addMember(String boardId, String username) {
        Board b = boards.get(boardId);
        if (b == null) return false;
        boolean changed = b.getMembers().add(username);
        if (changed) save();
        return changed;
    }

    public static Task addTask(String boardId, String title, String desc, String priority) {
        Board b = boards.get(boardId);
        if (b == null) return null;
        Task t = new Task(title, desc, priority);
        b.getTasks().add(t);
        save();
        return t;
    }

    public static boolean updateTaskStatus(String boardId, String taskId, String newStatus) {
        Board b = boards.get(boardId);
        if (b == null) return false;
        for (Task t : b.getTasks()) {
            if (t.getId().equals(taskId)) {
                // simple validation
                if (!List.of("todo","inProgress","done").contains(newStatus)) return false;
                // setter لازم است در Task اضافه شود
                t.setStatus(newStatus);
                save();
                return true;
            }
        }
        return false;
    }

    public static boolean deleteTask(String boardId, String taskId) {
        Board b = boards.get(boardId);
        if (b == null) return false;
        boolean changed = b.getTasks().removeIf(t -> t.getId().equals(taskId));
        if (changed) save();
        return changed;
    }
}
