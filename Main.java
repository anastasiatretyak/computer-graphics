import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(Window::new);
    }
}

class Window extends JFrame {

    DrawPanel panel;

    JComboBox<String> algorithmBox;
    JTextField x1Field, y1Field, x2Field, y2Field, rField;
    JLabel timeLabel;

    // ===== Новые границы =====
    static final int MIN_X = -50;
    static final int MAX_X = 50;
    static final int MIN_Y = -25;
    static final int MAX_Y = 25;

    Window() {
        setTitle("Rasterization Algorithms — with Grid, Axes and Input Limits");
        setSize(1200, 900);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        panel = new DrawPanel();

        // ===== Компоненты =====
        algorithmBox = new JComboBox<>(new String[]{
                "Пошаговый алгоритм",
                "ЦДА (DDA)",
                "Брезенхем (отрезок)",
                "Брезенхем (окружность)"
        });

        x1Field = new JTextField("-10");
        y1Field = new JTextField("-5");
        x2Field = new JTextField("20");
        y2Field = new JTextField("15");
        rField  = new JTextField("10");

        timeLabel = new JLabel("Время: ");

        JButton drawBtn = new JButton("Отрисовать");
        drawBtn.addActionListener(e -> drawAction());

        // ===== Верхняя панель controls (Переработана для вертикальной компоновки) =====
        JPanel controls = new JPanel();
        controls.setLayout(new GridBagLayout());
        // Увеличим высоту панели, чтобы вместить все элементы
        controls.setPreferredSize(new Dimension(1000, 200));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        // Настройка размера полей
        Dimension fieldSize = new Dimension(80, 24);
        x1Field.setPreferredSize(fieldSize);
        y1Field.setPreferredSize(fieldSize);
        x2Field.setPreferredSize(fieldSize);
        y2Field.setPreferredSize(fieldSize);
        rField.setPreferredSize(fieldSize);
        algorithmBox.setPreferredSize(new Dimension(200, 24));

        int row = 0; // Строка для GridBagLayout

        // ----------------------------------------------------
        // 1. ВЫБОР МЕТОДА (Строка 0)
        // ----------------------------------------------------
        c.gridx = 0; c.gridy = row; c.gridwidth = 1; c.anchor = GridBagConstraints.CENTER;
        controls.add(new JLabel("АЛГОРИТМ:"), c);
        c.gridx = 1; c.gridwidth = 3; c.anchor = GridBagConstraints.WEST;
        controls.add(algorithmBox, c);
        row++;

        // Разделитель
        c.gridx = 0; c.gridy = row; c.gridwidth = 4;
        controls.add(new JSeparator(SwingConstants.HORIZONTAL), c);
        row++;

        // ----------------------------------------------------
        // 2. ПАНЕЛИ ДЛЯ ВВОДА КООРДИНАТ/ПАРАМЕТРОВ (Строка 2)
        // Теперь все поля в одной горизонтальной панели
        // ----------------------------------------------------

        // ВСЕ поля ввода в одной FlowLayout панели
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));

        inputPanel.add(new JLabel("X1:")); inputPanel.add(x1Field);
        inputPanel.add(new JLabel("Y1:")); inputPanel.add(y1Field);
        inputPanel.add(Box.createRigidArea(new Dimension(10, 0))); // Отступ
        inputPanel.add(new JLabel("X2:")); inputPanel.add(x2Field);
        inputPanel.add(new JLabel("Y2:")); inputPanel.add(y2Field);
        inputPanel.add(Box.createRigidArea(new Dimension(10, 0))); // Отступ

        // Радиус R теперь помещен справа
        inputPanel.add(new JLabel("Радиус R:")); inputPanel.add(rField);

        c.gridx = 0; c.gridy = row; c.gridwidth = 4; // Занимает всю ширину
        controls.add(inputPanel, c);
        row++;

        // Разделитель
        c.gridx = 0; c.gridy = row; c.gridwidth = 4;
        controls.add(new JSeparator(SwingConstants.HORIZONTAL), c);
        row++;

        // ----------------------------------------------------
        // 3. КНОПКА И ВРЕМЯ (Строка 4)
        // ----------------------------------------------------

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        actionPanel.add(drawBtn);
        actionPanel.add(timeLabel);

        c.gridx = 0; c.gridy = row; c.gridwidth = 4;
        controls.add(actionPanel, c);
        row++;

        // ----------------------------------------------------
        // 4. КООРДИНАТНАЯ ПЛОСКОСТЬ (DrawPanel)
        // ----------------------------------------------------

        add(controls, BorderLayout.NORTH);
        add(panel, BorderLayout.CENTER);

        setVisible(true);
    }

    // ----- Ограничения -----
    int clampX(int v) {
        return Math.max(MIN_X, Math.min(MAX_X, v));
    }
    int clampY(int v) {
        return Math.max(MIN_Y, Math.min(MAX_Y, v));
    }

    void drawAction() {
        int x1 = clampX(Integer.parseInt(x1Field.getText()));
        int y1 = clampY(Integer.parseInt(y1Field.getText()));
        int x2 = clampX(Integer.parseInt(x2Field.getText()));
        int y2 = clampY(Integer.parseInt(y2Field.getText()));
        int r  = Integer.parseInt(rField.getText());

        // ограничиваем радиус
        r = Math.min(r, Math.min(MAX_X, MAX_Y) - 1);

        long start = System.nanoTime();

        String alg = (String) algorithmBox.getSelectedItem();
        List<Point> pixels =
                switch (alg) {
                    case "Пошаговый алгоритм" -> Algorithms.stepByStep(x1, y1, x2, y2);
                    case "ЦДА (DDA)" -> Algorithms.dda(x1, y1, x2, y2);
                    case "Брезенхем (отрезок)" -> Algorithms.bresenhamLine(x1, y1, x2, y2);
                    case "Брезенхем (окружность)" -> Algorithms.bresenhamCircle(x1, y1, r);
                    default -> new ArrayList<>();
                };

        long end = System.nanoTime();
        timeLabel.setText("Время: " + (end - start) + " нс");

        panel.setPixels(pixels);
    }
}

class DrawPanel extends JPanel {

    List<Point> pixels = new ArrayList<>();
    int scale = 12; // Масштаб 12 пикселей

    void setPixels(List<Point> p) {
        pixels = p;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        drawGrid(g);
        drawAxes(g);
        drawAxisLabels(g);
        drawScaleLabel(g);
        drawPixels(g);
    }

    /* ------------------ СЕТКА ------------------ */
    void drawGrid(Graphics g) {
        g.setColor(new Color(230, 230, 230));

        for (int x = 0; x < getWidth(); x += scale)
            g.drawLine(x, 0, x, getHeight());
        for (int y = 0; y < getHeight(); y += scale)
            g.drawLine(0, y, getWidth(), y);
    }

    /* ------------------ ОСИ ------------------ */
    void drawAxes(Graphics g) {
        g.setColor(Color.BLACK);

        // Выравниваем midX и midY по ближайшей линии сетки (кратной scale)
        int midX = (getWidth() / 2 / scale) * scale;
        int midY = (getHeight() / 2 / scale) * scale;

        g.drawLine(0, midY, getWidth(), midY);
        g.drawLine(midX, 0, midX, getHeight());

        g.drawString("0", midX + 5, midY - 5);
        g.drawString("X", getWidth() - 20, midY - 5);
        g.drawString("Y", midX + 5, 20);
    }

    /* ------------------ ПОДПИСИ ДЕЛЕНИЙ ------------------ */
    void drawAxisLabels(Graphics g) {
        g.setColor(Color.DARK_GRAY);
        g.setFont(new Font("Arial", Font.PLAIN, 12));

        // Используем выровненные midX и midY
        int midX = (getWidth() / 2 / scale) * scale;
        int midY = (getHeight() / 2 / scale) * scale;

        int labelStepX = 10;
        int labelStepY = 5;

        // X
        for (int i = Window.MIN_X; i <= Window.MAX_X; i++) {
            if (i == 0) continue;
            if (i % labelStepX != 0) continue;

            int xPixel = midX + i * scale;
            if (xPixel < 0 || xPixel > getWidth()) continue;

            g.drawLine(xPixel, midY - 4, xPixel, midY + 4);
            g.drawString(Integer.toString(i), xPixel - 10, midY + 18);
        }

        // Y
        for (int i = Window.MIN_Y; i <= Window.MAX_Y; i++) {
            if (i == 0) continue;
            if (i % labelStepY != 0) continue;

            int yPixel = midY - i * scale;
            if (yPixel < 0 || yPixel > getHeight()) continue;

            g.drawLine(midX - 4, yPixel, midX + 4, yPixel);
            g.drawString(Integer.toString(i), midX + 8, yPixel + 4);
        }
    }

    /* ------------------ ПОДПИСЬ МАСШТАБА ------------------ */
    void drawScaleLabel(Graphics g) {
        g.setColor(Color.BLACK);
        g.drawString("Масштаб: 1 клетка = " + scale + " px",
                10, getHeight() - 10);
    }

    /* ------------------ ПИКСЕЛИ ------------------ */
    void drawPixels(Graphics g) {
        g.setColor(Color.RED);

        // Используем выровненные midX и midY
        int midX = (getWidth() / 2 / scale) * scale;
        int midY = (getHeight() / 2 / scale) * scale;

        for (Point p : pixels) {

            if (p.x < Window.MIN_X || p.x > Window.MAX_X ||
                    p.y < Window.MIN_Y || p.y > Window.MAX_Y)
                continue;

            int px = midX + p.x * scale;
            int py = midY - p.y * scale;

            g.fillRect(px, py, scale, scale);
        }
    }
}

/* ------------------ АЛГОРИТМЫ ------------------ */
class Algorithms {

    static List<Point> stepByStep(int x1, int y1, int x2, int y2) {
        List<Point> result = new ArrayList<>();

        float dx = x2 - x1;
        float dy = y2 - y1;
        int steps = (int) Math.max(Math.abs(dx), Math.abs(dy));

        float x = x1;
        float y = y1;

        for (int i = 0; i <= steps; i++) {
            result.add(new Point(Math.round(x), Math.round(y)));
            x += dx / steps;
            y += dy / steps;
        }
        return result;
    }

    static List<Point> dda(int x1, int y1, int x2, int y2) {
        List<Point> result = new ArrayList<>();

        int dx = x2 - x1;
        int dy = y2 - y1;
        int steps = Math.max(Math.abs(dx), Math.abs(dy));

        float xInc = dx / (float) steps;
        float yInc = dy / (float) steps;

        float x = x1, y = y1;

        for (int i = 0; i <= steps; i++) {
            result.add(new Point(Math.round(x), Math.round(y)));
            x += xInc;
            y += yInc;
        }
        return result;
    }

    static List<Point> bresenhamLine(int x1, int y1, int x2, int y2) {
        List<Point> result = new ArrayList<>();

        int dx = Math.abs(x2 - x1);
        int dy = Math.abs(y2 - y1);
        int sx = x1 < x2 ? 1 : -1;
        int sy = y1 < y2 ? 1 : -1;
        int err = dx - dy;

        while (true) {
            result.add(new Point(x1, y1));
            if (x1 == x2 && y1 == y2) break;

            int e2 = 2 * err;
            if (e2 > -dy) { err -= dy; x1 += sx; }
            if (e2 < dx) { err += dx; y1 += sy; }
        }
        return result;
    }

    static List<Point> bresenhamCircle(int xc, int yc, int r) {
        List<Point> result = new ArrayList<>();

        int x = 0, y = r;
        int d = 3 - 2 * r;

        while (y >= x) {
            addCircle(result, xc, yc, x, y);
            x++;

            if (d > 0) {
                y--;
                d += 4 * (x - y) + 10;
            } else {
                d += 4 * x + 6;
            }
        }
        return result;
    }

    private static void addCircle(List<Point> list, int xc, int yc, int x, int y) {
        list.add(new Point(xc + x, yc + y));
        list.add(new Point(xc - x, yc + y));
        list.add(new Point(xc + x, yc - y));
        list.add(new Point(xc - x, yc - y));
        list.add(new Point(xc + y, yc + x));
        list.add(new Point(xc - y, yc + x));
        list.add(new Point(xc + y, yc - x));
        list.add(new Point(xc - y, yc - x));
    }
}