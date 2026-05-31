package ru.university.textbot.config;

public class BotConfig {
    // Telegram настройки - ЗАМЕНИТЕ НА СВОИ!
    public static final String BOT_USERNAME = "duplicate_analyzer31_bot";
    public static final String BOT_TOKEN = "8711774278:AAFqiwzwE9CtGzy-iMzN9OdMPqJVY-3vflY";
    // Прокси настройки - ВАЖНО! Нужно настроить
    public static final boolean USE_PROXY = true;  // ВКЛЮЧАЕМ ПРОКСИ

    // Если используешь VPN клиент (например, WireGuard, OpenVPN) - он создает интерфейс
    // Обычно прокси не нужен, просто включи VPN на компьютере

    // Если используешь SOCKS5 прокси (например, Tor или прокси-сервис)
    public static final String PROXY_HOST = "127.0.0.1";
    public static final int PROXY_PORT = 10808;  // SOCKS5 порт
    public static final String PROXY_TYPE = "SOCKS";  // SOCKS или HTTP

    // Если прокси требует логин/пароль
    public static final boolean PROXY_AUTH = false;
    public static final String PROXY_USER = "";
    public static final String PROXY_PASS = "";
    public static final String RESOURCES_PATH = "src/main/resources/";
}