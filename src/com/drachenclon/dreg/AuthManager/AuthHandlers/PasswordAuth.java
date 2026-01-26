package com.drachenclon.dreg.AuthManager.AuthHandlers;

import com.drachenclon.dreg.AuthManager.IAuthable;
import com.drachenclon.dreg.BanManager.BanHandler;
import com.drachenclon.dreg.ConfigManager.LanguageReader;
import com.drachenclon.dreg.Exceptions.StringCantBeValidatedException;
import com.drachenclon.dreg.FileManager.FileParser;
import com.drachenclon.dreg.HashManager.HashBuilder;
import com.drachenclon.dreg.MessageManager.MessageHandler;
import com.drachenclon.dreg.PlayerManager.Hash.HashService;
import com.drachenclon.dreg.PlayerManager.Hash.PlayerHashInfo;
import com.drachenclon.dreg.PlayerManager.PlayerInstance;
import com.drachenclon.dreg.PlayerManager.PlayerRepo;
import org.bukkit.entity.Player;

public class PasswordAuth implements IAuthable {

    @Override
    public boolean tryAuth(String username, String input) {
        return TryAuthWithPassword(username, input);
    }

    @Override
    public boolean tryAuth(Player player, String input) {
        return TryAuthWithPassword(player, input);
    }

    private boolean TryAuthWithPassword(Player player, String password) {
        return TryAuthWithPassword(player.getName(), password);
    }
    private boolean TryAuthWithPassword(String username, String password) {

        //PlayerInstance playerInstance = PlayerRepo.GetPlayerInstance(username);
        PlayerHashInfo hashInfo;
        try {
            hashInfo = new PlayerHashInfo(FileParser.GetPlayerInfo(username));
        } catch (StringCantBeValidatedException e) {
            return false;
        }
        boolean result = сheckPassword(password, hashInfo);

        PlayerInstance player = PlayerRepo.GetPlayerInstance(username);
        if (!result) {
            hashInfo.ReduceAttempts();

            if (!HashService.CheckAttempts(hashInfo)) {
                hashInfo.ResetAttempts();

                try {
                    String locale = "";
                    if (player != null) {
                        locale = player.GetPlayer().getLocale();
                    }

                    String message = LanguageReader.GetLocalizedLine("attempts_zero", locale);
                    message = MessageHandler.GetMessageFormat(message);

                    if (player != null) {
                        player.GetPlayer().kickPlayer(message);
                    }
                    BanHandler.Ban(username, message);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

        } else {
            if (player != null) {
                hashInfo.SetIpHash(HashBuilder.GetStringHash(player.GetPlayer().getAddress().getAddress().toString()
                        + hashInfo.GetSaltAsString()));
            }
            hashInfo.ResetAttempts();
        }
        if (player != null) {
            HashService.UpdateHash(player, new PlayerHashInfo(hashInfo));
        } else {
            HashService.UpdateHash(new PlayerHashInfo(hashInfo));
        }

        return result;
    }

    @Override
    public boolean сheckPassword(String rawPassword, PlayerHashInfo hashInfo) {
        String passwordHash = HashBuilder.GetStringHash(rawPassword + hashInfo.GetSaltAsString());
        return hashInfo.GetPasswordHashAsString().equals(passwordHash);
    }

    @Override
    public void onAuthFinish(Player player) {
        String message = LanguageReader.GetLocalizedLine("try_totp");
        MessageHandler.SendMessageWithFormat(player, message);
    }
}
