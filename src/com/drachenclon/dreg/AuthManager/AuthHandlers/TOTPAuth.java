package com.drachenclon.dreg.AuthManager.AuthHandlers;

import com.drachenclon.dreg.AuthManager.IAuthable;
import com.drachenclon.dreg.PlayerManager.Hash.PlayerHashInfo;
import org.bukkit.entity.Player;

public class TOTPAuth implements IAuthable {
    @Override
    public boolean tryAuth(String username, String input) {
        return false;
    }

    @Override
    public boolean tryAuth(Player player, String input) {
        return false;
    }

    @Override
    public boolean сheckPassword(String username, PlayerHashInfo hash) {
        return false;
    }
}
