package net.riezebos.bruus.tbd.discordconnector;

import meteordevelopment.discordipc.DiscordIPC;
import meteordevelopment.discordipc.RichPresence;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public final class DiscordConnector implements AutoCloseable {

    private static final long APPLICATION_ID = 1538958017670680587L;
    public static DiscordConnector instance = new DiscordConnector();

    // Every call into the Discord library runs on this one thread, never on the Swing thread,
    // so a slow or stuck Discord call can never hold up the game.
    // The thread is a daemon thread, so a stuck call never keeps the game from closing.
    private final ExecutorService discordThread = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "Discord-Connector");
        thread.setDaemon(true);
        return thread;
    });

    private DiscordConnector() {
    }

    public static DiscordConnector getInstance() {
        return instance;
    }


    private volatile boolean connected = false;

    /**
     * Queues the connection to Discord and returns at once.
     */
    public void connect() {
        runOnDiscordThread(this::connectNow);
    }

    private void connectNow() {
        if (connected) {
            return;
        }

        try {
            // Called from the library's read thread, for example when Discord rejects the application id
            DiscordIPC.setOnError((code, message) ->
                    log("Discord Rich Presence error " + code + ": " + message)
            );

            // Opens Discord's pipe and sends the handshake. A status set before Discord answers is held
            // by the library and sent once Discord is ready.
            connected = DiscordIPC.start(APPLICATION_ID, () ->
                    log("Connected to Discord Rich Presence as " + DiscordIPC.getUser().username + ".")
            );

            if (!connected) {
                log("Discord unavailable (no Discord pipe found); continuing without Rich Presence.");
            } else {
                log("Discord pipe opened, waiting for Discord to answer the handshake...");
            }

        } catch (Throwable e) {
            log("Discord unavailable (" + e + "); continuing without Rich Presence.");

            connected = false;
        }
    }

    /**
     * Queues a status update and returns at once. It is dropped when Discord is not connected.
     */
    public void setStatus(String details, String state) {
        runOnDiscordThread(() -> setStatusNow(details, state));
    }

    private void setStatusNow(String details, String state) {
        if (!isConnected()) {
            log("Discord status \"" + details + "\" not sent: not connected to Discord.");
            return;
        }

        // Discord shows an activity as "Playing" unless told otherwise
        RichPresence presence = new RichPresence();
        presence.setDetails(details);
        presence.setState(state);
        presence.setLargeImage("game_logo", "My Game");

        try {
            DiscordIPC.setActivity(presence);
            // Before Discord has answered the handshake, the library holds the status and sends it once Discord is ready
            log("Discord status sent: " + presence.toJson() + (DiscordIPC.getUser() == null ? " (held until Discord answers the handshake)" : ""));
        } catch (Throwable e) {
            log("Discord status \"" + details + "\" could not be sent: " + e);
            connected = false;
        }
    }

    // Written to startup_log.txt as well, as the packaged game has no console to show what went wrong
    private static void log(String message) {
        System.out.println(message);
        try {
            java.io.FileWriter fw = new java.io.FileWriter("startup_log.txt", true);
            java.io.PrintWriter pw = new java.io.PrintWriter(fw);
            pw.println("[" + java.time.LocalDateTime.now() + "] " + message);
            pw.close();
        } catch (java.io.IOException e) {
            // Silently fail if can't write to log
        }
    }


    public boolean isConnected() {
        // The library drops its connection when Discord closes it
        return connected
                && DiscordIPC.isConnected();
    }

    private void runOnDiscordThread(Runnable task) {
        if (discordThread.isShutdown()) {
            return;
        }

        try {
            discordThread.execute(task);
        } catch (Exception ignored) {
            // The thread was shut down between the check and the call
        }
    }

    /**
     * Shuts down the IPC connection; Discord clears the presence when the connection closes.
     * Waits at most one second, so a stuck Discord call cannot hold up closing the game.
     */
    @Override
    public void close() {
        if (discordThread.isShutdown()) {
            return;
        }

        try {
            Future<?> closing = discordThread.submit(this::closeNow);
            closing.get(1, TimeUnit.SECONDS);
        } catch (Exception ignored) {
        }

        discordThread.shutdownNow();
    }

    private void closeNow() {
        try {
            DiscordIPC.stop();
        } catch (Throwable ignored) {
        }

        connected = false;
    }
}
