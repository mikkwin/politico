package me.user.politico.player.model;

import java.util.UUID;

public class Player {
    private UUID uuid;
    private String username;
    private Integer money;

    public Player (UUID uuid, String username, Integer money) {
        this.uuid = uuid;
        this.money = money;
        this.username = username;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }
    
    public UUID getUuid() {
        return uuid;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getUsername() {
        return username;
    }

    public Integer getMoney() {
        return money;
    }

    public void setMoney(Integer money) {
        this.money = money;
    }
}
