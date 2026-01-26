package com.drachenclon.dreg.AuthManager;

import com.drachenclon.dreg.PlayerManager.Hash.PlayerHashInfo;
import org.bukkit.entity.Player;

public interface IAuthable {
    public boolean tryAuth(String username, String input);
    public boolean tryAuth(Player player, String password);
    public boolean сheckPassword(String username, PlayerHashInfo hash);
    public default void onAuthFinish(Player player) {}
}
