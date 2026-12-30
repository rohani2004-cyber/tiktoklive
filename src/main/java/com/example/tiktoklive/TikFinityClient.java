package com.example.tiktoklive;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.TimeUnit;

public class TikFinityClient {
    private final LiveActions actions;
    private final HttpClient http = HttpClient.newHttpClient();
    private WebSocket socket;
    private int session; // berubah setiap connect/disconnect

    public TikFinityClient(LiveActions actions) { this.actions = actions; }

    public synchronized void connect(String url) {
        disconnect();
        open(url, session);
    }

    public synchronized void disconnect() {
        session++;
        if (socket != null) socket.abort();
        socket = null;
    }

    private synchronized void open(String url, int id) {
        if (id != session) return;
        try {
            http.newWebSocketBuilder().buildAsync(URI.create(url), new Listener(url, id))
                .whenComplete((ws, error) -> {
                    synchronized (this) {
                        if (error != null) retry(url, id);
                        else if (id != session) ws.abort();
                        else {
                            socket = ws;
                            actions.status("Terhubung ke TikFinity.");
                        }
                    }
                });
        } catch (IllegalArgumentException e) {
            actions.status("URL di config tidak valid.");
        }
    }

    private synchronized void retry(String url, int id) {
        if (id != session) return;
        actions.status("Belum tersambung. Pastikan TikFinity terbuka. Coba lagi 5 detik...");
        CompletableFuture.delayedExecutor(5, TimeUnit.SECONDS).execute(() -> open(url, id));
    }

    private void handle(String json) {
        try {
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            String event = root.get("event").getAsString();
            if (!event.equals("gift") && !event.equals("follow")) return;
            JsonObject data = root.getAsJsonObject("data");
            JsonObject user = data.has("user") ? data.getAsJsonObject("user") : data;
            String id = text(user, "uniqueId");
            String nick = text(user, "nickname");
            if (event.equals("follow")) {
                actions.follow(id, nick);
                return;
            }
            // Gift beruntun: proses sekali saja saat combo selesai
            boolean streak = data.has("giftType") && data.get("giftType").getAsInt() == 1;
            if (streak && data.has("repeatEnd") && !data.get("repeatEnd").getAsBoolean()) return;
            int count = data.has("repeatCount") ? data.get("repeatCount").getAsInt() : 1;
            actions.gift(id, nick, text(data, "giftName"), count);
        } catch (RuntimeException e) {
            System.err.println("[TikTok] Pesan diabaikan: " + e.getMessage());
        }
    }

    private static String text(JsonObject o, String key) {
        return o.has(key) && !o.get(key).isJsonNull() ? o.get(key).getAsString() : "";
    }

    private class Listener implements WebSocket.Listener {
        private final StringBuilder buffer = new StringBuilder();
        private final String url;
        private final int id;

        Listener(String url, int id) { this.url = url; this.id = id; }

        @Override
        public CompletionStage<?> onText(WebSocket ws, CharSequence data, boolean last) {
            buffer.append(data);
            if (last) {
                handle(buffer.toString());
                buffer.setLength(0);
            }
            ws.request(1);
            return null;
        }

        @Override
        public CompletionStage<?> onClose(WebSocket ws, int code, String reason) {
            retry(url, id);
            return null;
        }

        @Override
        public void onError(WebSocket ws, Throwable error) { retry(url, id); }
    }
}
