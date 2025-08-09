package server.models;

public class User {
    private String username;
    private String hashedPassword;
    private String salt;

    public User (String username , String hashedPassword , String salt){
        this.username = username ;
        this.hashedPassword = hashedPassword ;
        this.salt = salt ;
    }

    public String getSalt() {
        return salt;
    }

    public void setSalt(String salt) {
        this.salt = salt;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getHashedPassword() {
        return hashedPassword;
    }

    public void setHashedPassword(String hashedPassword) {
        this.hashedPassword = hashedPassword;
    }
}
