package server.core;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import server.data.BoardStorage;
import server.data.UserStorage;
import server.models.Board;
import server.models.Task;

import java.net.InetAddress;
import java.util.List;

public class CommandProcessor {

    public static JsonObject process(JsonObject req, ConnectionContext ctx, InetAddress clientAddr) {
        String action = req.get("action").getAsString();
        JsonObject res = new JsonObject();

        switch (action) {
            case "register": {
                String u = req.get("username").getAsString();
                String p = req.get("password").getAsString();
                boolean ok = UserStorage.register(u, p);
                res.addProperty("status", ok ? "success" : "fail");
                res.addProperty("message", ok ? "User registered." : "Username taken.");
                break;
            }
            case "login": {
                String u = req.get("username").getAsString();
                String p = req.get("password").getAsString();
                boolean ok = UserStorage.login(u, p);
                if (ok) ctx.setUsername(u);
                res.addProperty("status", ok ? "success" : "fail");
                res.addProperty("message", ok ? "Welcome!" : "Invalid login.");
                break;
            }
            case "logout": {
                ctx.setUsername(null);
                ctx.setCurrentBoard(null);
                res.addProperty("status", "success");
                res.addProperty("message", "Logged out.");
                break;
            }
            case "create_board": {
                requireLogin(ctx, res);
                if (!res.has("status")) {
                    String name = req.get("boardName").getAsString();
                    Board b = BoardStorage.createBoard(name, ctx.getUsername());
                    res.addProperty("status", "success");
                    res.addProperty("boardId", b.getId());
                }
                break;
            }
            case "list_boards": {
                requireLogin(ctx, res);
                if (!res.has("status")) {
                    List<Board> boards = BoardStorage.listBoardsFor(ctx.getUsername());
                    JsonArray arr = new JsonArray();
                    for (Board b : boards) {
                        JsonObject o = new JsonObject();
                        o.addProperty("id", b.getId());
                        o.addProperty("name", b.getName());
                        arr.add(o);
                    }
                    res.addProperty("status", "success");
                    res.add("boards", arr);
                }
                break;
            }
            case "add_user_to_board": {
                requireLogin(ctx, res);
                if (!res.has("status")) {
                    String boardId = req.get("boardId").getAsString();
                    String user = req.get("user").getAsString();
                    Board b = BoardStorage.get(boardId);
                    if (b == null) {
                        fail(res, "Board not found.");
                    } else if (!b.getOwnerUsername().equals(ctx.getUsername())) {
                        fail(res, "Only owner can add members.");
                    } else {
                        boolean ok = BoardStorage.addMember(boardId, user);
                        res.addProperty("status", ok ? "success" : "fail");
                        res.addProperty("message", ok ? "User added." : "Already a member or user invalid.");
                    }
                }
                break;
            }
            case "view_board": {
                requireLogin(ctx, res);
                if (!res.has("status")) {
                    String boardId = req.get("boardId").getAsString();
                    Board b = BoardStorage.get(boardId);
                    if (b == null || !b.getMembers().contains(ctx.getUsername())) {
                        fail(res, "Access denied or board not found.");
                    } else {
                        ctx.setCurrentBoard(boardId);
                        res.addProperty("status", "success");
                        res.addProperty("message", "Entered board mode.");
                    }
                }
                break;
            }
            case "add_task": {
                requireBoard(ctx, res);
                if (!res.has("status")) {
                    String title = req.get("title").getAsString();
                    String desc  = req.get("description").getAsString();
                    String prio  = req.get("priority").getAsString();
                    Task t = BoardStorage.addTask(ctx.getCurrentBoard(), title, desc, prio);
                    if (t == null) fail(res, "Board not found.");
                    else {
                        res.addProperty("status", "success");
                        res.addProperty("taskId", t.getId());
                        // TODO: push UDP to other members
                    }
                }
                break;
            }
            case "list_tasks": {
                requireBoard(ctx, res);
                if (!res.has("status")) {
                    Board b = BoardStorage.get(ctx.getCurrentBoard());
                    JsonArray arr = new JsonArray();
                    for (Task t : b.getTasks()) {
                        JsonObject o = new JsonObject();
                        o.addProperty("id", t.getId());
                        o.addProperty("title", t.getTitle());
                        o.addProperty("status", t.getStatus());
                        o.addProperty("priority", t.getPriority());
                        arr.add(o);
                    }
                    res.addProperty("status", "success");
                    res.add("tasks", arr);
                }
                break;
            }
            case "update_task_status": {
                requireBoard(ctx, res);
                if (!res.has("status")) {
                    String taskId = req.get("taskId").getAsString();
                    String newStatus = req.get("newStatus").getAsString();
                    boolean ok = BoardStorage.updateTaskStatus(ctx.getCurrentBoard(), taskId, newStatus);
                    res.addProperty("status", ok ? "success" : "fail");
                    res.addProperty("message", ok ? "Updated." : "Not found or invalid status.");
                    // TODO: push UDP
                }
                break;
            }
            case "delete_task": {
                requireBoard(ctx, res);
                if (!res.has("status")) {
                    String taskId = req.get("taskId").getAsString();
                    boolean ok = BoardStorage.deleteTask(ctx.getCurrentBoard(), taskId);
                    res.addProperty("status", ok ? "success" : "fail");
                    res.addProperty("message", ok ? "Deleted." : "Not found.");
                    // TODO: push UDP
                }
                break;
            }
            default:
                fail(res, "Unknown command.");
        }
        return res;
    }

    private static void requireLogin(ConnectionContext ctx, JsonObject res) {
        if (ctx.getUsername() == null) fail(res, "Login required.");
    }
    private static void requireBoard(ConnectionContext ctx, JsonObject res) {
        if (ctx.getUsername() == null) { fail(res, "Login required."); return; }
        if (ctx.getCurrentBoard() == null) fail(res, "Use view_board first.");
    }
    private static void fail(JsonObject res, String msg) {
        res.addProperty("status", "fail");
        res.addProperty("message", msg);
    }
}
