package ru.smoragd.mantis.model;

public record UserData(String username, String email, String password, String accessLevel) {

    public UserData() {
        this("", "", "", "reporter");
    }

    public UserData withUsername(String username) {
        return new UserData(username, this.email, this.password, this.accessLevel);
    }

    public UserData withEmail(String email) {
        return new UserData(this.username, email, this.password, this.accessLevel);
    }

    public UserData withPassword(String password) {
        return new UserData(this.username, this.email, password, this.accessLevel);
    }

    public UserData withAccessLevel(String accessLevel) {
        return new UserData(this.username, this.email, this.password, accessLevel);
    }
}