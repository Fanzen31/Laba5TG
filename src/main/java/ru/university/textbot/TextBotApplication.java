package ru.university.textbot;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;
import ru.university.textbot.config.BotConfig;
import ru.university.textbot.processor.TextProcessor;

import java.net.InetSocketAddress;
import java.net.Proxy;
import java.util.concurrent.TimeUnit;

public class TextBotApplication {
    private static final ObjectMapper mapper = new ObjectMapper();
    private static long lastUpdateId = 0;
    private static OkHttpClient httpClient;

    public static void main(String[] args) {
        System.out.println("🚀 Запуск бота-анализатора дубликатов");
        System.out.println("🤖 Имя бота: @" + BotConfig.BOT_USERNAME);
        System.out.println("🔑 Токен: " + BotConfig.BOT_TOKEN.substring(0, 10) + "...");

        // Настраиваем HTTP клиент
        OkHttpClient.Builder clientBuilder = new OkHttpClient.Builder()
                .connectTimeout(60, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS);

        // Настраиваем прокси если нужно
        if (BotConfig.USE_PROXY) {
            Proxy.Type proxyType = BotConfig.PROXY_TYPE.equalsIgnoreCase("SOCKS") ?
                    Proxy.Type.SOCKS : Proxy.Type.HTTP;
            Proxy proxy = new Proxy(proxyType,
                    new InetSocketAddress(BotConfig.PROXY_HOST, BotConfig.PROXY_PORT));
            clientBuilder.proxy(proxy);
            System.out.println("🌐 Прокси: " + BotConfig.PROXY_TYPE + "://" +
                    BotConfig.PROXY_HOST + ":" + BotConfig.PROXY_PORT);
        } else {
            System.out.println("🌐 Работа без прокси");
        }

        httpClient = clientBuilder.build();

        // Проверяем подключение
        if (!testConnection()) {
            System.err.println("❌ Не удалось подключиться к Telegram API");
            System.err.println("💡 Проверь настройки прокси или отключи VPN");
            return;
        }

        System.out.println("\n✅ Бот запущен и готов к работе!");
        System.out.println("📊 Режим: Long Polling (свой реализация)");
        System.out.println("💡 Отправь /start @" + BotConfig.BOT_USERNAME);
        System.out.println("🛑 Для остановки нажми Ctrl+C\n");

        // Бесконечный цикл опроса
        while (true) {
            try {
                getUpdates();
                Thread.sleep(500); // Пауза 0.5 секунды
            } catch (InterruptedException e) {
                System.out.println("\n👋 Бот остановлен");
                break;
            } catch (Exception e) {
                System.err.println("❌ Ошибка: " + e.getMessage());
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException ignored) {}
            }
        }
    }

    private static boolean testConnection() {
        try {
            String url = "https://api.telegram.org/bot" + BotConfig.BOT_TOKEN + "/getMe";
            Request request = new Request.Builder().url(url).build();

            try (Response response = httpClient.newCall(request).execute()) {
                String body = response.body().string();
                JsonNode root = mapper.readTree(body);

                if (root.get("ok").asBoolean()) {
                    String name = root.get("result").get("first_name").asText();
                    System.out.println("✅ Подключение успешно! Бот: " + name);
                    return true;
                } else {
                    System.out.println("❌ Ошибка: " + body);
                    return false;
                }
            }
        } catch (Exception e) {
            System.err.println("❌ Ошибка подключения: " + e.getMessage());
            return false;
        }
    }

    private static void getUpdates() {
        try {
            String url = "https://api.telegram.org/bot" + BotConfig.BOT_TOKEN +
                    "/getUpdates?timeout=30&offset=" + (lastUpdateId + 1);

            Request request = new Request.Builder().url(url).build();

            try (Response response = httpClient.newCall(request).execute()) {
                String body = response.body().string();
                JsonNode root = mapper.readTree(body);

                if (root.get("ok").asBoolean()) {
                    JsonNode updates = root.get("result");

                    for (JsonNode update : updates) {
                        long updateId = update.get("update_id").asLong();
                        lastUpdateId = Math.max(lastUpdateId, updateId);

                        JsonNode message = update.get("message");
                        if (message != null && message.has("text")) {
                            String text = message.get("text").asText();
                            long chatId = message.get("chat").get("id").asLong();
                            String firstName = message.get("from").get("first_name").asText();

                            System.out.println("\n📨 Новое сообщение от @" + firstName + ": " + text);

                            String answer = processMessage(text, firstName);
                            sendMessage(chatId, answer);
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("❌ Ошибка getUpdates: " + e.getMessage());
        }
    }

    private static String processMessage(String text, String userName) {
        if (text.equals("/start")) {
            return String.format(
                    "👋 Привет, %s!\n\n" +
                            "Я бот-анализатор дубликатов.\n" +
                            "Найду все символы, которые повторяются в тексте.\n\n" +
                            "📌 Пример: \"программирование\" → \"р, а, м, и\"\n\n" +
                            "🔧 /help - справка\n" +
                            "ℹ️ /about - информация",
                    userName);
        } else if (text.equals("/help")) {
            return "🤖 Отправь любой текст, я найду повторяющиеся символы.\n\n" +
                    "✨ Примеры:\n" +
                    "\"привет мир\" → \"р, и\"\n" +
                    "\"аааббвггг\" → \"а, б, г\"\n\n" +
                    "📌 Команды: /start, /help, /about";
        } else if (text.equals("/about")) {
            return "ℹ️ Анализатор дубликатов \n" +
                    "👨‍💻 Лабораторная работа \n" +
                    "00\n" +
                    "🌐 Прокси: " + (BotConfig.USE_PROXY ? "включен" : "выключен");
        } else {
            String result = TextProcessor.findDuplicateChars(text);
            return String.format("🔍 \"%s\"\n\n Повторяющиеся символы:\n%s",
                    text.length() > 30 ? text.substring(0, 27) + "..." : text,
                    result);
        }
    }

    private static void sendMessage(long chatId, String text) {
        try {
            String url = "https://api.telegram.org/bot" + BotConfig.BOT_TOKEN + "/sendMessage";

            String json = "{\"chat_id\":" + chatId + ",\"text\":" + mapper.writeValueAsString(text) + "}";
            RequestBody body = RequestBody.create(json, MediaType.parse("application/json"));
            Request request = new Request.Builder().url(url).post(body).build();

            try (Response response = httpClient.newCall(request).execute()) {
                if (response.isSuccessful()) {
                    System.out.println("✅ Ответ отправлен");
                } else {
                    System.err.println("❌ Ошибка отправки: " + response.body().string());
                }
            }
        } catch (Exception e) {
            System.err.println("❌ Ошибка отправки сообщения: " + e.getMessage());
        }
    }
}