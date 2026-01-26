package com.drachenclon.dreg.AuthManager;

import org.bukkit.entity.Player;

public interface IAuthable {
    public boolean tryAuth(String username, String input);
    public boolean tryAuth(Player player, String password);
}
