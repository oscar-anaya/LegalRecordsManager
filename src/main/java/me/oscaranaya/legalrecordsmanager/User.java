package me.oscaranaya.legalrecordsmanager;

public class User {
    private String userName;
    private String password;

    public User(String name) {
        this.userName = name;
        if(this.getUserName().equals("Oscar"))
            password = "Carmen";
        else if(this.getUserName().equals("Raul"))
            password = "Alma";
    }

    public String getUserName() {
        return userName;
    }
    public String getPassword() {
        return password;
    }
}
