import java.io.*;
import java.util.*;

class ReportStyle {
    private String fontFamily = "Arial";
    private int fontSize = 12;
    private String textColor = "black";
    private String backgroundColor = "white";

    public ReportStyle() {}
    public ReportStyle(String fontFamily, int fontSize, String textColor, String backgroundColor) {
        this.fontFamily = fontFamily;
        this.fontSize = fontSize;
        this.textColor = textColor;
        this.backgroundColor = backgroundColor;
    }

    public String getFontFamily() { return fontFamily; }
    public void setFontFamily(String fontFamily) { this.fontFamily = fontFamily; }
    public int getFontSize() { return fontSize; }
    public void setFontSize(int fontSize) { this.fontSize = fontSize; }
    public String getTextColor() { return textColor; }
    public void setTextColor(String textColor) { this.textColor = textColor; }
    public String getBackgroundColor() { return backgroundColor; }
    public void setBackgroundColor(String backgroundColor) { this.backgroundColor = backgroundColor; }
}

interface IReportBuilder {
    IReportBuilder setHeader(String header);
    IReportBuilder setContent(String content);
    IReportBuilder setFooter(String footer);
    IReportBuilder addSection(String title, String text);
    IReportBuilder setStyle(ReportStyle style);
    Report getReport();
}

class Report {
    private String header;
    private String content;
    private String footer;
    private List<ReportSection> sections = new ArrayList<>();
    private ReportStyle style = new ReportStyle();

    public String getHeader() { return header; }
    public void setHeader(String header) { this.header = header; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getFooter() { return footer; }
    public void setFooter(String footer) { this.footer = footer; }
    public List<ReportSection> getSections() { return sections; }
    public void addSection(ReportSection section) { sections.add(section); }
    public ReportStyle getStyle() { return style; }
    public void setStyle(ReportStyle style) { this.style = style; }

    public void display() {
        System.out.println("ЗАГОЛОВОК: " + header);
        System.out.println("СОДЕРЖИМОЕ: " + content);
        for (ReportSection section : sections) {
            System.out.println("  СЕКЦИЯ: " + section.getTitle());
            System.out.println("    " + section.getText());
        }
        System.out.println("ПОДВАЛ: " + footer);
        System.out.println("СТИЛЬ: " + style.getFontFamily() + ", " + style.getFontSize() + "pt");
    }

    public void exportToFile(String filename) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            writer.write("=== " + header + " ===\n\n");
            writer.write(content + "\n\n");
            for (ReportSection section : sections) {
                writer.write("--- " + section.getTitle() + " ---\n");
                writer.write(section.getText() + "\n\n");
            }
            writer.write("--- " + footer + " ---\n");
        }
    }
}

class ReportSection {
    private String title;
    private String text;

    public ReportSection(String title, String text) {
        this.title = title;
        this.text = text;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
}

class TextReportBuilder implements IReportBuilder {
    private Report report;

    public TextReportBuilder() {
        report = new Report();
    }

    public IReportBuilder setHeader(String header) {
        report.setHeader(header);
        return this;
    }

    public IReportBuilder setContent(String content) {
        report.setContent(content);
        return this;
    }

    public IReportBuilder setFooter(String footer) {
        report.setFooter(footer);
        return this;
    }

    public IReportBuilder addSection(String title, String text) {
        report.addSection(new ReportSection(title, text));
        return this;
    }

    public IReportBuilder setStyle(ReportStyle style) {
        report.setStyle(style);
        return this;
    }

    public Report getReport() {
        return report;
    }
}

class HtmlReportBuilder implements IReportBuilder {
    private Report report;

    public HtmlReportBuilder() {
        report = new Report();
    }

    public IReportBuilder setHeader(String header) {
        report.setHeader("<h1>" + header + "</h1>");
        return this;
    }

    public IReportBuilder setContent(String content) {
        report.setContent("<p>" + content + "</p>");
        return this;
    }

    public IReportBuilder setFooter(String footer) {
        report.setFooter("<footer>" + footer + "</footer>");
        return this;
    }

    public IReportBuilder addSection(String title, String text) {
        ReportSection section = new ReportSection(
                "<h2>" + title + "</h2>",
                "<div>" + text + "</div>"
        );
        report.addSection(section);
        return this;
    }

    public IReportBuilder setStyle(ReportStyle style) {
        report.setStyle(style);
        return this;
    }

    public Report getReport() {
        return report;
    }
}

class ReportDirector {
    public Report createSimpleReport(IReportBuilder builder) {
        return builder.setHeader("Простой отчет")
                .setContent("Это простой отчет")
                .setFooter("Конец отчета")
                .getReport();
    }

    public Report createFullReport(IReportBuilder builder) {
        return builder.setHeader("Полный отчет")
                .setContent("Основное содержание")
                .addSection("Введение", "Вводная часть")
                .addSection("Основная часть", "Детальное описание")
                .addSection("Заключение", "Выводы")
                .setFooter("Страница 1")
                .getReport();
    }

    public Report createCustomReport(IReportBuilder builder, String title, String[] sections) {
        builder.setHeader(title);
        for (int i = 0; i < sections.length; i++) {
            builder.addSection("Секция " + (i+1), sections[i]);
        }
        return builder.setFooter("Сгенерировано автоматически").getReport();
    }
}