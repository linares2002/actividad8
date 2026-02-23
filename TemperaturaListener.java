package org.example;

import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;

public class TemperaturaListener extends ListenerAdapter {

    // Configuración de la base de datos PostgreSQL
    private static final String DB_URL  = "jdbc:postgresql://localhost:5432/prueba";
    private static final String DB_USER = "postgres";
    private static final String DB_PASS = "oretania";

    @Override
    public void onMessageReceived(MessageReceivedEvent event) {

        // Ignorar mensajes del propio bot para evitar bucles
        if (event.getAuthor().isBot()) return;

        String mensaje = event.getMessage().getContentRaw().trim();

        if (mensaje.equalsIgnoreCase("!temperatura")) {
            String respuesta = obtenerUltimaTemperatura();
            event.getChannel().sendMessage(respuesta).queue();

        } else if (mensaje.equalsIgnoreCase("!ayuda")) {
            String ayuda = "**Comandos disponibles:**\n"
                    + "`!temperatura` — Muestra el último valor de temperatura registrado.\n"
                    + "`!ayuda`       — Muestra este mensaje de ayuda.";
            event.getChannel().sendMessage(ayuda).queue();
        }
    }

    private String obtenerUltimaTemperatura() {
        String sql = "SELECT temp, time FROM dht11 ORDER BY time DESC LIMIT 1";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            if (rs.next()) {
                double temp = rs.getDouble("temp");
                Timestamp time = rs.getTimestamp("time");
                return String.format("🌡️ **Última temperatura registrada:** %.1f °C\n🕐 **Hora:** %s", temp, time);
            } else {
                return "⚠️ No hay datos de temperatura disponibles en la base de datos.";
            }

        } catch (Exception e) {
            System.err.println("Error al consultar la base de datos: " + e.getMessage());
            return "❌ Error al acceder a la base de datos. Comprueba que PostgreSQL está en ejecución.";
        }
    }
}