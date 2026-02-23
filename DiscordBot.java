package org.example;

import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.requests.GatewayIntent;

public class DiscordBot {

    // Sustituir por el token real obtenido en el Portal de Desarrolladores de Discord
    private static final String BOT_TOKEN = "AQUI_TU_TOKEN";

    public static void main(String[] args) throws InterruptedException {

        JDA jda = JDABuilder.createDefault(BOT_TOKEN)
                // Es obligatorio activar este intent para leer el contenido de los mensajes
                .enableIntents(GatewayIntent.MESSAGE_CONTENT,
                        GatewayIntent.GUILD_MESSAGES)
                .addEventListeners(new TemperaturaListener())
                .build();

        // Esperar a que el bot esté completamente conectado antes de continuar
        jda.awaitReady();

        System.out.println("Bot iniciado correctamente.");
        System.out.println("Servidor conectado: " + jda.getGuilds().size() + " servidor(es).");
        System.out.println("Esperando comandos (!temperatura, !ayuda)...");
    }
}