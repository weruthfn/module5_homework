import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== ТЕСТИРОВАНИЕ SINGLETON (ConfigurationManager) ===\n");
        testSingleton();

        System.out.println("\n=== ТЕСТИРОВАНИЕ BUILDER (Report Builder) ===\n");
        testBuilder();

        System.out.println("\n=== ТЕСТИРОВАНИЕ PROTOTYPE (Order Prototype) ===\n");
        testPrototype();
    }

    static void testSingleton() {
        ConfigurationManager config1 = ConfigurationManager.getInstance();
        ConfigurationManager config2 = ConfigurationManager.getInstance();

        System.out.println("config1 == config2: " + (config1 == config2));

        config1.displaySettings();

        config1.setSetting("app.theme", "dark");
        config1.setSetting("app.language", "en");

        System.out.println("После изменений:");
        config2.displaySettings();

        ExecutorService executor = Executors.newFixedThreadPool(3);
        for (int i = 0; i < 3; i++) {
            executor.submit(() -> {
                ConfigurationManager threadConfig = ConfigurationManager.getInstance();
                threadConfig.setSetting("thread." + Thread.currentThread().getId(), "active");
                System.out.println("Поток " + Thread.currentThread().getId() +
                        " получил настройку app.name: " +
                        threadConfig.getSetting("app.name"));
            });
        }
        executor.shutdown();

        config1.saveConfiguration();
    }

    static void testBuilder() {
        ReportDirector director = new ReportDirector();

        System.out.println("Текстовый отчет:");
        TextReportBuilder textBuilder = new TextReportBuilder();
        Report textReport = director.createSimpleReport(textBuilder);
        textReport.display();

        System.out.println("\nHTML отчет:");
        HtmlReportBuilder htmlBuilder = new HtmlReportBuilder();
        Report htmlReport = director.createFullReport(htmlBuilder);
        htmlReport.display();

        System.out.println("\nПользовательский отчет:");
        TextReportBuilder customBuilder = new TextReportBuilder();
        String[] sections = {"Данные за январь", "Данные за февраль", "Данные за март"};
        Report customReport = director.createCustomReport(customBuilder, "Квартальный отчет", sections);
        customReport.display();

        try {
            customReport.exportToFile("report.txt");
            System.out.println("Отчет сохранен в файл report.txt");
        } catch (Exception e) {
            System.err.println("Ошибка сохранения: " + e.getMessage());
        }
    }

    static void testPrototype() {
        Order originalOrder = new Order();
        originalOrder.setOrderId("ORD-001");
        originalOrder.setCustomerName("Амир садикжанов");
        originalOrder.setCustomerEmail("amir@email.com");
        originalOrder.setDeliveryAddress("ул. Абая, д.1");
        originalOrder.setDeliveryCost(300);
        originalOrder.setPaymentMethod("Банковская карта");

        originalOrder.addProduct(new Product("P001", "Ноутбук", 50000, 1));
        originalOrder.addProduct(new Product("P002", "Мышь", 1500, 1));
        originalOrder.addProduct(new Product("P003", "Коврик", 800, 1));

        originalOrder.addDiscount(new Discount("SALE10", 10, "Сезонная распродажа"));

        System.out.println("Оригинальный заказ:");
        originalOrder.displayOrder();

        Order clonedOrder = originalOrder.deepClone();
        clonedOrder.setOrderId("ORD-002");

        clonedOrder.getProducts().get(0).setQuantity(2);
        clonedOrder.getProducts().get(1).setQuantity(2);

        clonedOrder.addDiscount(new Discount("WELCOME5", 5, "Скидка новому клиенту"));

        System.out.println("\n=== ЗАКАЗ №" + clonedOrder.getOrderId() + " ===");
        System.out.println("Клиент: " + clonedOrder.getCustomerName() + " (" + clonedOrder.getCustomerEmail() + ")");
        System.out.println("Дата: " + clonedOrder.getOrderDate());
        System.out.println("Статус: " + clonedOrder.getStatus());
        System.out.println("\nТовары:");
        for (Product product : clonedOrder.getProducts()) {
            System.out.println("  " + product);
        }
        System.out.println("\nСумма: " + clonedOrder.calculateSubtotal() + ".0 тг");
        System.out.println("Доставка: " + clonedOrder.getDeliveryCost() + ".0 тг");
        if (!clonedOrder.getDiscounts().isEmpty()) {
            System.out.println("Скидки:");
            for (Discount discount : clonedOrder.getDiscounts()) {
                System.out.println("  " + discount);
            }
        }
        System.out.println("ИТОГО: " + clonedOrder.calculateTotal() + " тг");
        System.out.println("Способ оплаты: " + clonedOrder.getPaymentMethod());
        System.out.println("Адрес доставки: " + clonedOrder.getDeliveryAddress());
        System.out.println("========================");

        System.out.println("\nПроверка независимости объектов:");
        System.out.println("Оригинальный заказ: " + originalOrder.getOrderId() + ", сумма: " + originalOrder.calculateTotal());
        System.out.println("Клонированный заказ: " + clonedOrder.getOrderId() + ", сумма: " + clonedOrder.calculateTotal());
    }
}