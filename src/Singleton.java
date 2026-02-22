import java.io.*;
import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

class ConfigurationManager {
    private static volatile ConfigurationManager instance;
    private static final ReentrantLock lock = new ReentrantLock();

    private Map<String, String> settings;
    private static final String CONFIG_FILE = "config.properties";

    private ConfigurationManager() {
        settings = new HashMap<>();
        loadConfiguration();
    }

    public static ConfigurationManager getInstance() {
        if (instance == null) {
            synchronized (ConfigurationManager.class) {
                if (instance == null) {
                    instance = new ConfigurationManager();
                }
            }
        }
        return instance;
    }

    private void loadConfiguration() {
        File configFile = new File(CONFIG_FILE);
        if (configFile.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(configFile))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split("=", 2);
                    if (parts.length == 2) {
                        settings.put(parts[0].trim(), parts[1].trim());
                    }
                }
                System.out.println("Конфигурация загружена из файла");
            } catch (IOException e) {
                System.err.println("Ошибка загрузки конфигурации: " + e.getMessage());
            }
        } else {
            loadDefaultConfiguration();
        }
    }

    private void loadDefaultConfiguration() {
        settings.put("app.name", "MyApplication");
        settings.put("app.version", "1.0.0");
        settings.put("app.language", "ru");
        settings.put("db.host", "localhost");
        settings.put("db.port", "3306");
        settings.put("db.name", "mydb");
        settings.put("max.users", "100");
        System.out.println("Загружена конфигурация по умолчанию");
    }

    public void saveConfiguration() {
        lock.lock();
        try {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(CONFIG_FILE))) {
                for (Map.Entry<String, String> entry : settings.entrySet()) {
                    writer.write(entry.getKey() + "=" + entry.getValue());
                    writer.newLine();
                }
                System.out.println("Конфигурация сохранена в файл");
            } catch (IOException e) {
                System.err.println("Ошибка сохранения конфигурации: " + e.getMessage());
            }
        } finally {
            lock.unlock();
        }
    }

    public String getSetting(String key) {
        lock.lock();
        try {
            if (!settings.containsKey(key)) {
                throw new IllegalArgumentException("Настройка не найдена: " + key);
            }
            return settings.get(key);
        } finally {
            lock.unlock();
        }
    }

    public void setSetting(String key, String value) {
        lock.lock();
        try {
            settings.put(key, value);
        } finally {
            lock.unlock();
        }
    }

    public Map<String, String> getAllSettings() {
        lock.lock();
        try {
            return new HashMap<>(settings);
        } finally {
            lock.unlock();
        }
    }

    public void loadFromDatabase(String connectionString) {
        lock.lock();
        try {
            System.out.println("Загрузка настроек из БД: " + connectionString);
            settings.put("db.loaded", "true");
            settings.put("db.connection", connectionString);
        } finally {
            lock.unlock();
        }
    }

    public void displaySettings() {
        lock.lock();
        try {
            System.out.println("\n=== ТЕКУЩИЕ НАСТРОЙКИ ===");
            for (Map.Entry<String, String> entry : settings.entrySet()) {
                System.out.println(entry.getKey() + " = " + entry.getValue());
            }
            System.out.println("==========================\n");
        } finally {
            lock.unlock();
        }
    }
}
