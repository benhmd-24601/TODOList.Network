package server.models;

import java.util.*;

public class Board {
    private String id;
    private String name;
    private String ownerUsername;
    private Set<String> members = new HashSet<>();
    private List<Task> tasks = new ArrayList<>();

    public Board(String name, String ownerUsername) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.ownerUsername = ownerUsername;
        this.members.add(ownerUsername);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getOwnerUsername() {
        return ownerUsername;
    }

    public Set<String> getMembers() {
        return members;
    }

    public List<Task> getTasks() {
        return tasks;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setTasks(List<Task> tasks) {
        this.tasks = tasks;
    }

    public void setMembers(Set<String> members) {
        this.members = members;
    }

    public void setOwnerUsername(String ownerUsername) {
        this.ownerUsername = ownerUsername;
    }

    public void setName(String name) {
        this.name = name;
    }
}
