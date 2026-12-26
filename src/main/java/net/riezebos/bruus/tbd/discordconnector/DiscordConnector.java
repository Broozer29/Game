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
                    System.out.println("Discord Rich Presence error " + code + ": " + message)
            );

            // Opens Discord's pipe and sends the handshake. A status set before Discord answers is held
            // by the library and sent once Discord is ready.
            connected = DiscordIPC.start(APPLICATION_ID, () ->
                    System.out.println("Connected to Discord Rich Presence.")
            );

            if (!connected) {
                System.out.println(
                        "Discord unavailable; continuing without Rich Presence."
                );
            }

        } catch (Throwable e) {
            System.out.println(
                    "Discord unavailable; continuing without Rich Presence."
            );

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
            return;
        }

        // Discord shows an activity as "Playing" unless told otherwise
        RichPresence presence = new RichPresence();
        presence.setDetails(details);
        presence.setState(state);
        presence.setLargeImage("game_logo", "My Game");

        try {
            DiscordIPC.setActivity(presence);
        } catch (Throwable e) {
            connected = false;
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
