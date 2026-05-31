package ru.university.textbot;

import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import ru.university.textbot.config.BotConfig;
import ru.university.textbot.processor.TextProcessor;

import okhttp3.OkHttpClient;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.util.concurrent.TimeUnit;

public class TextProcessorBot implements LongPollingSingleThreadUpdateConsumer {
    private final TelegramClient telegramClient;

    public TextProcessorBot(String botToken) {
        System.out.println("🔌 Инициализация Telegram клиента...");

        // Создаем кастомный OkHttpClient с прокси
        OkHttpClient.Builder httpClientBuilder = new OkHttpClient.Builder()
                .connectTimeout(60, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS);

        // Настраиваем прокси
        if (BotConfig.USE_PROXY) {
            Proxy.Type proxyType = BotConfig.PROXY_TYPE.equalsIgnoreCase("SOCKS") ?
                    Proxy.Type.SOCKS : Proxy.Type.HTTP;

            Proxy proxy = new Proxy(proxyType,
                    new InetSocketAddress(BotConfig.PROXY_HOST, BotConfig.PROXY_PORT));
            httpClientBuilder.proxy(proxy);

            System.out.println("🌐 Прокси настроен: " + BotConfig.PROXY_TYPE + "://" +
                    BotConfig.PROXY_HOST + ":" + BotConfig.PROXY_PORT);
        } else {
            System.out.println("🌐 Работа без прокси");
        }

        OkHttpClient okHttpClient = httpClientBuilder.build();
        this.telegramClient = new OkHttpTelegramClient(okHttpClient, botToken);
        System.out.println("✅ Telegram клиент инициализирован");
        System.out.println("📡 Ожидание сообщений...\n");
    }

    @Override
    public void consume(Update update) {
        // Логируем ВСЕ обновления
        System.out.println("📥 Получено обновление! Update ID: " + update.getUpdateId());

        if (update.hasMessage()) {
            System.out.println("📨 Есть сообщение!");

            if (update.getMessage().hasText()) {
                String userMessageText = update.getMessage().getText();
                long chatId = update.getMessage().getChatId();
                String userName = update.getMessage().getFrom().getFirstName();

                System.out.println("👤 От: " + userName);
                System.out.println("💬 Текст: " + userMessageText);
                System.out.println("🆔 Chat ID: " + chatId);

                String answerText;

                if (userMessageText.equals("/start")) {
                    answerText = String.format(
                            "👋 Привет, %s!\n\n" +
                                    "Я бот-анализатор дубликатов. Найду все символы, " +
                                    "которые повторяются в тексте более одного раза.\n\n" +
                                    "📌 Пример: \"программирование\" → \"р, а, м, и\"\n\n" +
                                    "🔧 /help - справка\n" +
                                    "ℹ️ /about - информация",
                            userName
                    );
                } else if (userMessageText.equals("/help")) {
                    answerText =
                            "🤖 Как использовать:\n\n" +
                                    "1️⃣ Отправь любой текст\n" +
                                    "2️⃣ Я найду повторяющиеся символы\n\n" +
                                    "✨ Примеры:\n" +
                                    "\"привет мир\" → \"р, и\"\n" +
                                    "\"аааббвггг\" → \"а, б, г\"";
                } else if (userMessageText.equals("/about")) {
                    answerText =
                            "ℹ️ Анализатор дубликатов v1.0\n" +
                                    "👨‍💻 Лабораторная работа №5\n" +
                                    "🔧 Telegram Bot ";
                } else {
                    String result = TextProcessor.findDuplicateChars(userMessageText);
                    answerText = String.format(
                            "🔍 \"%s\"\n\n📊 Повторяющиеся символы:\n%s",
                            userMessageText.length() > 30 ?
                                    userMessageText.substring(0, 27) + "..." : userMessageText,
                            result
                    );
                }

                System.out.println("📤 Отправляю ответ...");

                SendMessage reply = SendMessage.builder()
                        .chatId(chatId)
                        .text(answerText)
                        .build();

                try {
                    telegramClient.execute(reply);
                    System.out.println("✅ Ответ отправлен!\n");
                } catch (TelegramApiException e) {
                    System.err.println("❌ Ошибка отправки: " + e.getMessage());
                    e.printStackTrace();
                }
            } else {
                System.out.println("⚠️ Сообщение без текста (фото/стикер/другое)");
            }
        } else {
            System.out.println("⚠️ Обновление не содержит сообщения: " + update);
        }
    }
}