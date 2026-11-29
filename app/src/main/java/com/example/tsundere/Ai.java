package com.example.tsundere;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/** Запрос к любому API, совместимому с OpenAI (chat completions). */
final class Ai {
    static final String DEFAULT_URL = "https://openrouter.ai/api/v1/chat/completions";
    static final String DEFAULT_MODEL = "openrouter/free";

    static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("settings", Context.MODE_PRIVATE);
    }

    /** Блокирующий вызов, запускать не в главном потоке. */
    static String rewrite(Context context, String text) throws Exception {
        SharedPreferences p = prefs(context);
        String key = p.getString("key", "");
        if (key.isEmpty()) {
            throw new IOException("Нет API-ключа. Открой приложение «Стилька» и вставь его.");
        }
        URL url = new URL(p.getString("url", DEFAULT_URL));
        if (!"https".equals(url.getProtocol())) {
            throw new IOException("Адрес API должен начинаться с https://");
        }

        JSONArray messages = new JSONArray()
                .put(new JSONObject().put("role", "system")
                        .put("content", Styles.systemPrompt(context)))
                .put(new JSONObject().put("role", "user").put("content", text));
        byte[] body = new JSONObject()
                .put("model", p.getString("model", DEFAULT_MODEL))
                .put("messages", messages)
                .toString().getBytes(StandardCharsets.UTF_8);

        HttpURLConnection c = (HttpURLConnection) url.openConnection();
        try {
            c.setRequestMethod("POST");
            c.setConnectTimeout(15000);
            c.setReadTimeout(60000);
            c.setDoOutput(true);
            c.setRequestProperty("Content-Type", "application/json");
            c.setRequestProperty("Authorization", "Bearer " + key);
            try (OutputStream out = c.getOutputStream()) {
                out.write(body);
            }

            int code = c.getResponseCode();
            String response = read(code < 400 ? c.getInputStream() : c.getErrorStream());
            if (code >= 400) {
                throw new IOException("Ошибка API " + code + ": " + response);
            }
            JSONObject message = new JSONObject(response)
                    .getJSONArray("choices").getJSONObject(0).getJSONObject("message");
            String result = message.isNull("content") ? "" : message.getString("content").trim();
            if (result.isEmpty()) {
                throw new IOException("Модель вернула пустой ответ, попробуй ещё раз.");
            }
            return result;
        } finally {
            c.disconnect();
        }
    }

    private static String read(InputStream in) throws IOException {
        if (in == null) return "";
        try (InputStream stream = in) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int n;
            while ((n = stream.read(buffer)) != -1) out.write(buffer, 0, n);
            return out.toString("UTF-8");
        }
    }
}
