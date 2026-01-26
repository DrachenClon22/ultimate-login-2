package com.drachenclon.dreg.Commands;

import com.drachenclon.dreg.AuthManager.AuthHandler;
import com.drachenclon.dreg.AuthManager.AuthTypes;
import com.drachenclon.dreg.AuthManager.IAuthable;
import com.drachenclon.dreg.BanManager.BanHandler;
import com.drachenclon.dreg.ConfigManager.LanguageReader;
import com.drachenclon.dreg.Exceptions.StringCantBeValidatedException;
import com.drachenclon.dreg.FileManager.FileManager;
import com.drachenclon.dreg.FileManager.FileParser;
import com.drachenclon.dreg.HashManager.HashBuilder;
import com.drachenclon.dreg.MessageManager.MessageHandler;
import com.drachenclon.dreg.PlayerManager.Hash.HashService;
import com.drachenclon.dreg.PlayerManager.Hash.PlayerHashInfo;
import com.drachenclon.dreg.PlayerManager.PlayerRepo;
import com.drachenclon.dreg.TOTPManager.TOTPHandler;
import com.drachenclon.dreg.UltimateLogin;
import com.drachenclon.dreg.ValidatorManager.ValidationResult;
import com.drachenclon.dreg.ValidatorManager.Validator;
import org.apache.logging.log4j.message.Message;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class TotpCommand implements CommandExecutor {

    UltimateLogin _plugin;

    public TotpCommand(UltimateLogin plugin) {
        _plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        Player player = null;
        if (sender instanceof Player) {
            player = (Player)sender;
        }
        String message = "";

        if (player == null) {
            System.out.println("Command cannot be used from console");
            return true;
        }

        if (!cmd.testPermission(sender)) {
            message = LanguageReader.GetLine("no_permission");
            MessageHandler.SendMessageWithConfigValue(player, message);
            return true;
        }

        if (args.length > 0) {
            try {
                switch(args[0]) {
                    case "enable": {
                        // TODO: add check if already enabled
                        message = LanguageReader.GetLine("totp_code");
                        MessageHandler.SendMessageWithCustomValue(player, message, "{totp_code}", TOTPHandler.getTOTPToken(player));

                        message = LanguageReader.GetLine("totp_enabled");
                        MessageHandler.SendMessageWithFormat(player, message);
                        return true;
                    }
                    case "disable": {
                        // TODO: add check if already disabled
                        PlayerHashInfo hash = new PlayerHashInfo(FileParser.GetPlayerInfo(player.getName()));
                        hash.SetAuthType(AuthTypes.PASSWORD);
                        message = LanguageReader.GetLine("totp_disabled");
                        MessageHandler.SendMessageWithFormat(player, message);
                        return true;
                    }
                    default: {
                        return TOTPHandler.checkTOTPResult(args[0]);
                    }
                }
            }
            catch (IndexOutOfBoundsException e) {
                if (sender instanceof Player) {
                    MessageHandler.SendMessageWithConfigValue((Player)sender, LanguageReader.GetLine("specify_args"));
                }
            }
            catch (Exception e) {
                if (sender instanceof Player) {
                    MessageHandler.SendErrorMessage((Player)sender, "error", "DE0001");
                    return true;
                }
                e.printStackTrace();
            }
        }

        return false;
    }
}
