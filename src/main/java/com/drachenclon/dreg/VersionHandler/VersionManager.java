package com.drachenclon.dreg.VersionHandler;

import com.drachenclon.dreg.UltimateLogin;
import org.bukkit.plugin.PluginDescriptionFile;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public final class VersionManager {
    private static UltimateLogin _plugin;

    public static void init(UltimateLogin plugin) {
        _plugin = plugin;
    }

    public static boolean checkVersion() {
        Version pluginYaml = getCurrentVersionFromFile();
        Version net = getCurrentVersionFromNet();

        return pluginYaml.compareTo(net) >= 0;
    }

    public static Version getCurrentVersionFromFile() {
        PluginDescriptionFile pdf = _plugin.getDescription();
        return new Version(pdf.getVersion());
    }

    public static Version getCurrentVersionFromNet() {
        String result = "0.0.0";
        try {
            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(5))
                    .build();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.github.com/repos/DrachenClon22/ultimate-login-2/releases/latest"))
                    .header("User-Agent", "UltimateLogin-Updater")
                    .header("Accept", "application/vnd.github.v3+json")
                    .timeout(Duration.ofSeconds(5))
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                JSONParser parser = new JSONParser();
                JSONObject jsonObject = (JSONObject) parser.parse(response.body());
                String tagName = (String) jsonObject.get("tag_name");
                if (tagName != null) {
                    result = tagName;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new Version(result);
    }
}
