package com.mydisciples2.util;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Одноразовый генератор заглушек. Запускать main() один раз.
 * Создаёт PNG в src/main/resources/images/.
 * Также используется ResourceLoader как in-memory fallback.
 */
public class ImageStubGenerator {

    private static final Path OUTPUT_DIR = Path.of("src/main/resources/images");

    // Список всех юнитов (имя файла -> подпись -> цвет)
    private record UnitIcon(String key, String label, Color color) {}

    private static final List<UnitIcon> UNITS = List.of(
            // Люди
            new UnitIcon("hero", "Герой", new Color(180, 140, 40)),
            new UnitIcon("swordsman", "Мечник", new Color(150, 130, 90)),
            new UnitIcon("squire", "Оруженосец", new Color(160, 140, 100)),
            new UnitIcon("knight", "Рыцарь", new Color(170, 150, 110)),
            new UnitIcon("apprentice_mage", "Маг посл.", new Color(80, 100, 180)),
            new UnitIcon("fire_mage", "Маг огня", new Color(180, 80, 40)),
            new UnitIcon("archmage", "Верх. маг", new Color(120, 60, 200)),
            new UnitIcon("recruit_archer", "Новобранец", new Color(100, 140, 80)),
            new UnitIcon("expert_archer", "Опыт. лучник", new Color(80, 120, 60)),
            new UnitIcon("crossbowman", "Арбалетчик", new Color(60, 100, 50)),
            new UnitIcon("healer", "Целитель", new Color(200, 200, 150)),
            new UnitIcon("light_priest", "Жрец света", new Color(220, 210, 130)),
            new UnitIcon("priest", "Священник", new Color(240, 230, 160)),
            // Орки
            new UnitIcon("goblin", "Гоблин", new Color(90, 130, 60)),
            new UnitIcon("goblin_archer", "Гоблин-лучник", new Color(80, 120, 50)),
            new UnitIcon("orc", "Орк", new Color(70, 100, 50)),
            new UnitIcon("orc_chief", "Орк вождь", new Color(100, 60, 40)),
            new UnitIcon("orc_shaman", "Орк шаман", new Color(120, 80, 140)),
            // Нежить
            new UnitIcon("zombie", "Зомби", new Color(80, 100, 80)),
            new UnitIcon("skeleton", "Скелет", new Color(180, 180, 170)),
            new UnitIcon("skeleton_archer", "Скелет-лучник", new Color(160, 160, 150)),
            new UnitIcon("banshee", "Баньши", new Color(100, 120, 160)),
            new UnitIcon("lich", "Лич", new Color(60, 80, 120)),
            // Демоны
            new UnitIcon("imp", "Бес", new Color(160, 60, 60)),
            new UnitIcon("fire_imp", "Огн. бес", new Color(200, 90, 40)),
            new UnitIcon("demon", "Демон", new Color(140, 30, 30)),
            new UnitIcon("succubus", "Суккуб", new Color(160, 60, 120)),
            new UnitIcon("archdemon", "Архидемон", new Color(100, 20, 20)),
            new UnitIcon("boss", "Босс", new Color(60, 10, 10))
    );

    private static final List<String> ITEMS = List.of(
            "boots1", "sword1", "armor1", "banner_accuracy", "artifact1_paralysis",
            "boots2", "sword2", "armor2", "banner_armor1", "artifact2_double_attack",
            "sword3", "armor3", "banner_attack", "armor4", "banner_armor2"
    );

    public static void main(String[] args) throws IOException {
        Files.createDirectories(OUTPUT_DIR);
        System.out.println("Генерация заглушек в " + OUTPUT_DIR.toAbsolutePath());

        generateBackgrounds();
        generateButtons();
        generateStatIcons();
        generateUnitIcons();
        generateMiniIcons();
        generateItemIcons();
        generateMisc();

        System.out.println("Готово. Файлов: " + OUTPUT_DIR.toFile().listFiles().length);
    }

    // ---------- Фоны ----------

    private static void generateBackgrounds() throws IOException {
        write("menu_bg.png", drawBackground(Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT, "MY DISCIPLES 2", true));
        write("map_bg.png", drawBackground(Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT, "", false));
        write("battle_bg.png", drawBackground(Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT, "", false));
        write("squad_bg.png", drawBackground(Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT, "", false));
    }

    private static BufferedImage drawBackground(int w, int h, String title, boolean withTitle) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Вертикальный градиент
        GradientPaint gp = new GradientPaint(0, 0, new Color(26, 20, 16),
                0, h, new Color(58, 42, 30));
        g.setPaint(gp);
        g.fillRect(0, 0, w, h);

        // Виньетка
        RadialGradientPaint vg = new RadialGradientPaint(
                new Point(w / 2, h / 2), Math.max(w, h) / 2f,
                new float[]{0.5f, 1f},
                new Color[]{new Color(0, 0, 0, 0), new Color(0, 0, 0, 180)});
        g.setPaint(vg);
        g.fillRect(0, 0, w, h);

        // Рамка
        g.setColor(new Color(184, 134, 11));
        g.setStroke(new BasicStroke(6));
        g.drawRect(10, 10, w - 20, h - 20);

        if (withTitle) {
            g.setColor(new Color(212, 175, 55));
            g.setFont(new Font("Serif", Font.BOLD, 96));
            FontMetrics fm = g.getFontMetrics();
            int tx = (w - fm.stringWidth(title)) / 2;
            int ty = h / 2 - 40;
            g.drawString(title, tx, ty);

            g.setColor(new Color(139, 0, 0));
            g.setFont(new Font("Serif", Font.ITALIC, 28));
            String sub = "Gothic Strategy";
            fm = g.getFontMetrics();
            g.drawString(sub, (w - fm.stringWidth(sub)) / 2, ty + 50);
        }
        g.dispose();
        return img;
    }

    // ---------- Кнопки ----------

    private static void generateButtons() throws IOException {
        String[][] btns = {
                {Constants.IMG_BTN_NEW_GAME, "Новая игра"},
                {Constants.IMG_BTN_EXIT, "Выход"},
                {Constants.IMG_BTN_SQUAD, "Отряд"},
                {Constants.IMG_BTN_END_TURN, "Конец хода"},
                {Constants.IMG_BTN_MENU, "В меню"},
                {Constants.IMG_BTN_ATTACK, "Атака"},
                {Constants.IMG_BTN_DEFEND, "Защита"},
                {Constants.IMG_BTN_SKIP, "Пропуск"},
                {Constants.IMG_BTN_SPELL_HEAL, "Лечить\n25%"},
                {Constants.IMG_BTN_SPELL_ARMOR, "Броня\n25%"},
                {Constants.IMG_BTN_SPELL_MOVE, "Мув\n50%"},
                {Constants.IMG_BTN_SPELL_DAMAGE, "Урон\n30"}
        };
        for (String[] b : btns) {
            write(b[0], drawButton(180, 60, b[1]));
        }
    }

    private static BufferedImage drawButton(int w, int h, String text) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Фон кнопки
        GradientPaint gp = new GradientPaint(0, 0, new Color(60, 45, 30),
                0, h, new Color(30, 22, 15));
        g.setPaint(gp);
        g.fillRoundRect(0, 0, w, h, 12, 12);

        // Рамка
        g.setColor(new Color(184, 134, 11));
        g.setStroke(new BasicStroke(3));
        g.drawRoundRect(2, 2, w - 4, h - 4, 12, 12);

        // Текст (поддержка \n)
        g.setColor(new Color(232, 220, 192));
        g.setFont(new Font("Serif", Font.BOLD, text.contains("\n") ? 16 : 20));
        String[] lines = text.split("\n");
        FontMetrics fm = g.getFontMetrics();
        int totalH = lines.length * fm.getHeight();
        int startY = (h - totalH) / 2 + fm.getAscent();
        for (int i = 0; i < lines.length; i++) {
            int tx = (w - fm.stringWidth(lines[i])) / 2;
            g.drawString(lines[i], tx, startY + i * fm.getHeight());
        }
        g.dispose();
        return img;
    }

    // ---------- Иконки статов ----------

    private static void generateStatIcons() throws IOException {
        write(Constants.IMG_STAT_HP, drawStatIcon("♥", new Color(200, 40, 40)));
        write(Constants.IMG_STAT_DAMAGE, drawStatIcon("⚔", new Color(200, 150, 60)));
        write(Constants.IMG_STAT_ACCURACY, drawStatIcon("◎", new Color(120, 200, 120)));
        write(Constants.IMG_STAT_INITIATIVE, drawStatIcon("⚡", new Color(240, 220, 80)));
        write(Constants.IMG_STAT_ARMOR, drawStatIcon("⛨", new Color(150, 160, 180)));
        write(Constants.IMG_STAT_XP, drawStatIcon("★", new Color(212, 175, 55)));
    }

    private static BufferedImage drawStatIcon(String symbol, Color color) {
        int s = Constants.STAT_ICON_SIZE;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(color);
        g.setFont(new Font("Serif", Font.BOLD, 18));
        FontMetrics fm = g.getFontMetrics();
        int tx = (s - fm.stringWidth(symbol)) / 2;
        int ty = (s - fm.getHeight()) / 2 + fm.getAscent();
        g.drawString(symbol, tx, ty);
        g.dispose();
        return img;
    }

    // ---------- Иконки юнитов ----------

    private static void generateUnitIcons() throws IOException {
        for (UnitIcon u : UNITS) {
            write(Constants.UNIT_ICON_PREFIX + u.key() + ".png",
                    drawUnitIcon(u, Constants.UNIT_ICON_SIZE, 80, 80));
        }
    }

    private static void generateMiniIcons() throws IOException {
        for (UnitIcon u : UNITS) {
            write(Constants.UNIT_MINI_PREFIX + u.key() + ".png",
                    drawUnitIcon(u, Constants.MINI_ICON_SIZE, 40, 40));
        }
    }

    private static BufferedImage drawUnitIcon(UnitIcon u, int size, int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Силуэт: голова + тело
        g.setColor(u.color());
        int cx = w / 2;
        g.fillOval(cx - w / 5, h / 6, w * 2 / 5, h / 4);          // голова
        g.fillRoundRect(cx - w / 3, h / 2 - h / 10, w * 2 / 3, h / 2, 10, 10); // тело

        // Тёмная обводка
        g.setColor(new Color(0, 0, 0, 120));
        g.setStroke(new BasicStroke(2));
        g.drawOval(cx - w / 5, h / 6, w * 2 / 5, h / 4);
        g.drawRoundRect(cx - w / 3, h / 2 - h / 10, w * 2 / 3, h / 2, 10, 10);

        // Подпись (только для больших)
        if (size >= Constants.UNIT_ICON_SIZE) {
            g.setColor(new Color(232, 220, 192));
            g.setFont(new Font("Serif", Font.BOLD, 12));
            FontMetrics fm = g.getFontMetrics();
            String[] words = u.label().split(" ");
            int y = h - 4 - (words.length - 1) * fm.getHeight();
            for (String word : words) {
                g.drawString(word, (w - fm.stringWidth(word)) / 2, y);
                y += fm.getHeight();
            }
        }
        g.dispose();
        return img;
    }

    // ---------- Иконки предметов ----------

    private static void generateItemIcons() throws IOException {
        for (int i = 0; i < ITEMS.size(); i++) {
            String key = ITEMS.get(i);
            Color c = itemColor(key);
            write(Constants.ITEM_ICON_PREFIX + key + ".png",
                    drawItemIcon(key, c, Constants.ITEM_ICON_SIZE));
        }
        // Зелье отдельно
        write(Constants.IMG_POTION, drawItemIcon("potion", new Color(180, 40, 60), Constants.ITEM_ICON_SIZE));
    }

    private static Color itemColor(String key) {
        if (key.startsWith("sword")) return new Color(200, 200, 210);
        if (key.startsWith("armor")) return new Color(130, 140, 160);
        if (key.startsWith("boots")) return new Color(120, 80, 50);
        if (key.startsWith("banner")) return new Color(150, 40, 60);
        if (key.startsWith("artifact")) return new Color(180, 140, 200);
        return new Color(180, 180, 180);
    }

    private static BufferedImage drawItemIcon(String key, Color color, int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Рамка-слот
        g.setColor(new Color(40, 30, 20));
        g.fillRoundRect(0, 0, size, size, 8, 8);
        g.setColor(new Color(184, 134, 11));
        g.setStroke(new BasicStroke(2));
        g.drawRoundRect(1, 1, size - 2, size - 2, 8, 8);

        // Символ предмета
        g.setColor(color);
        g.setFont(new Font("Serif", Font.BOLD, 12));
        String shortName = key.length() > 6 ? key.substring(0, 6) : key;
        FontMetrics fm = g.getFontMetrics();
        g.drawString(shortName, (size - fm.stringWidth(shortName)) / 2, size / 2 + 4);
        g.dispose();
        return img;
    }

    // ---------- Прочее ----------

    private static void generateMisc() throws IOException {
        write(Constants.IMG_CORPSE, drawCorpse());
        write(Constants.IMG_CHEST, drawChest());
        write(Constants.IMG_HERO_DOLL, drawHeroDoll());
        write(Constants.IMG_SLOT, drawSlot());
    }

    private static BufferedImage drawCorpse() {
        int w = 64, h = 64;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(220, 220, 200));
        g.setFont(new Font("Serif", Font.BOLD, 28));
        g.drawString("☠", w / 2 - 14, h / 2 + 10);
        g.dispose();
        return img;
    }

    private static BufferedImage drawChest() {
        int w = 56, h = 56;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(110, 70, 30));
        g.fillRoundRect(6, 20, w - 12, h - 26, 6, 6);
        g.setColor(new Color(184, 134, 11));
        g.fillRoundRect(6, 12, w - 12, 16, 8, 8);
        g.setColor(new Color(60, 40, 20));
        g.fillRect(w / 2 - 3, 26, 6, 10);
        g.dispose();
        return img;
    }

    private static BufferedImage drawHeroDoll() {
        int w = 160, h = 260;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        // Силуэт рыцаря
        g.setColor(new Color(90, 80, 70));
        g.fillOval(w / 2 - 25, 10, 50, 50);            // голова
        g.fillRoundRect(w / 2 - 40, 60, 80, 110, 20, 20); // торс
        g.fillRoundRect(w / 2 - 35, 170, 30, 80, 10, 10); // левая нога
        g.fillRoundRect(w / 2 + 5, 170, 30, 80, 10, 10);  // правая нога
        // Обводка
        g.setColor(new Color(184, 134, 11));
        g.setStroke(new BasicStroke(3));
        g.drawOval(w / 2 - 25, 10, 50, 50);
        g.drawRoundRect(w / 2 - 40, 60, 80, 110, 20, 20);
        g.dispose();
        return img;
    }

    private static BufferedImage drawSlot() {
        int s = 56;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(40, 30, 20, 200));
        g.fillRoundRect(0, 0, s, s, 8, 8);
        g.setColor(new Color(184, 134, 11));
        g.setStroke(new BasicStroke(2));
        g.drawRoundRect(1, 1, s - 2, s - 2, 8, 8);
        g.dispose();
        return img;
    }

    // ---------- Утилиты ----------

    private static void write(String filename, BufferedImage img) throws IOException {
        File out = OUTPUT_DIR.resolve(filename).toFile();
        ImageIO.write(img, "png", out);
        System.out.println("  + " + filename);
    }

    /**
     * In-memory заглушка для ResourceLoader (если PNG отсутствует).
     */
    public static BufferedImage stubFor(String filename) {
        BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(60, 45, 30));
        g.fillRect(0, 0, 64, 64);
        g.setColor(new Color(184, 134, 11));
        g.drawRect(0, 0, 63, 63);
        g.setColor(new Color(232, 220, 192));
        g.setFont(new Font("Serif", Font.PLAIN, 9));
        String name = filename.length() > 10 ? filename.substring(0, 10) : filename;
        g.drawString(name, 4, 34);
        g.dispose();
        return img;
    }
}