package be.kdg.platform.platformcorebackend.player.domain.model;

public class Player {
    private final PlayerId id;
    private String username;
    private String email;

    public Player(PlayerId id, String username, String email) {
        this.id = id;
        this.username = username;
        this.email = email;
    }

    public PlayerId getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }

    // later we can add library, friends, etc.
}