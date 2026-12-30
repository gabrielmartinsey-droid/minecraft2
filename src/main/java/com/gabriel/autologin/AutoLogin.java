package com.gabriel.autologin;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

public class AutoLogin implements ClientModInitializer {
    private int espera = -1;

    @Override
    public void onInitializeClient() {
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            espera = -1;
            var servidor = client.getCurrentServer();
            if (servidor == null) return; // mundo local

            String host = servidor.ip.trim().toLowerCase(Locale.ROOT).split(":")[0];
            if (host.equals("bawmc.net") || host.endsWith(".bawmc.net")) {
                espera = 60; // 3 segundos
            }
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> espera = -1);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (espera < 0 || client.player == null) return;
            if (espera-- > 0) return;

            try {
                Path arquivo = FabricLoader.getInstance().getConfigDir().resolve("autologin.txt");
                String senha = Files.readString(arquivo).trim();
                if (!senha.isEmpty()) {
                    client.player.connection.sendCommand("login " + senha);
                }
            } catch (Exception e) {
                System.err.println("[AutoLogin] Nao consegui ler config/autologin.txt");
            }
        });
    }
}
