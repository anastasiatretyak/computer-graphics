import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class ImageProcessingApp extends JFrame {
    private BufferedImage originalImage;
    private BufferedImage processedImage;

    private JLabel originalImageLabel;
    private JLabel processedImageLabel;
    private JComboBox<String> methodComboBox;

    // --- Слайдеры для параметров ---
    private JSlider windowSizeSlider;
    private JSlider niblackKSlider;       // НОВЫЙ Слайдер для коэффициента k (Niblack)
    private JSlider bernsenContrastSlider; // НОВЫЙ Слайдер для порога контраста (Bernsen)
    private JSlider contrastSlider;
    private JSlider brightnessSlider;

    private JLabel statusLabel;
    private JPanel parametersPanel;

    public ImageProcessingApp() {
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Обработка изображений - Лабораторная работа");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));

        createTopPanel();
        createImagePanels();

        setPreferredSize(new Dimension(1400, 800)); // Увеличим ширину для новых слайдеров
        pack();

        setLocationRelativeTo(null);

        updateParametersVisibility();
    }

    private void createTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JPanel mainControlPanel = new JPanel();
        mainControlPanel.setLayout(new BoxLayout(mainControlPanel, BoxLayout.Y_AXIS));

        // --- 1. Панель кнопок Загрузить/Сохранить ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton loadButton = new JButton("Загрузить изображение");
        loadButton.addActionListener(e -> openImage());
        JButton saveButton = new JButton("Сохранить результат");
        saveButton.addActionListener(e -> saveProcessedImage());
        buttonPanel.add(loadButton);
        buttonPanel.add(saveButton);
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // --- 2. Панель выбора метода и кнопки Применить ---
        JPanel methodAndApplyPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        methodAndApplyPanel.add(new JLabel("Метод обработки:"));
        String[] methods = {
                "Локальная пороговая обработка (Niblack)",
                "Локальная пороговая обработка (Bernsen)",
                "Линейное контрастирование",
                "Яркость и контраст"
        };
        methodComboBox = new JComboBox<>(methods);
        methodComboBox.setPreferredSize(new Dimension(300, 25));

        methodComboBox.addActionListener(e -> updateParametersVisibility());
        methodAndApplyPanel.add(methodComboBox);

        JButton applyButton = new JButton("Применить обработку");
        applyButton.addActionListener(e -> applyProcessing());
        methodAndApplyPanel.add(applyButton);
        methodAndApplyPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // --- 3. Панель параметров (скрываемая) ---
        parametersPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        parametersPanel.setBorder(BorderFactory.createTitledBorder("Параметры"));
        parametersPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Параметры для всех локальных методов
        createSliderPanel("Размер окна (нечет.):", 3, 31, 15, 10, 2, "windowSize", parametersPanel);

        // --- НОВЫЕ СЛАЙДЕРЫ ДЛЯ ЛОКАЛЬНОЙ ОБРАБОТКИ ---
        // Niblack k (-1.0 to 0.0), используем целые числа для слайдера и делим на 100 в методе
        createSliderPanel("Коэффициент k (Niblack, x/100):", -100, 0, -20, 20, 5, "niblackK", parametersPanel);
        // Bernsen Contrast Threshold (0 to 50)
        createSliderPanel("Порог контраста (Bernsen):", 0, 50, 15, 10, 5, "bernsenContrast", parametersPanel);

        // Параметры для Яркости и контраста
        createSliderPanel("Контраст (%):", 50, 200, 100, 50, 0, "contrast", parametersPanel);
        createSliderPanel("Яркость:", -100, 100, 0, 50, 0, "brightness", parametersPanel);

        parametersPanel.setVisible(false);

        mainControlPanel.add(buttonPanel);
        mainControlPanel.add(methodAndApplyPanel);
        mainControlPanel.add(parametersPanel);

        // --- 4. Статус бар ---
        statusLabel = new JLabel("Загрузите изображение для начала работы");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));

        topPanel.add(mainControlPanel, BorderLayout.NORTH);
        topPanel.add(statusLabel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);
    }

    private void createSliderPanel(String labelText, int min, int max, int value,
                                   int majorTick, int minorTick, String name, JPanel parentPanel) {
        JPanel sliderContainer = new JPanel();
        sliderContainer.setLayout(new BoxLayout(sliderContainer, BoxLayout.Y_AXIS));
        // Уменьшим ширину, чтобы влезло больше слайдеров
        sliderContainer.setPreferredSize(new Dimension(200, 60));
        sliderContainer.setMinimumSize(sliderContainer.getPreferredSize());
        sliderContainer.setMaximumSize(sliderContainer.getPreferredSize());

        JLabel label = new JLabel(labelText);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        sliderContainer.add(label);

        JSlider slider = new JSlider(min, max, value);
        slider.setMajorTickSpacing(majorTick);
        slider.setMinorTickSpacing(minorTick);
        slider.setPaintTicks(true);
        slider.setPaintLabels(true);
        slider.setName(name);
        slider.setAlignmentX(Component.LEFT_ALIGNMENT);
        sliderContainer.add(slider);

        parentPanel.add(sliderContainer);

        // Присвоение переменным класса
        if ("windowSize".equals(name)) {
            this.windowSizeSlider = slider;
        } else if ("contrast".equals(name)) {
            this.contrastSlider = slider;
        } else if ("brightness".equals(name)) {
            this.brightnessSlider = slider;
        } else if ("niblackK".equals(name)) {
            this.niblackKSlider = slider;
        } else if ("bernsenContrast".equals(name)) {
            this.bernsenContrastSlider = slider;
        }
    }

    private void updateParametersVisibility() {
        String selectedMethod = (String) methodComboBox.getSelectedItem();

        boolean showParameters = false;

        Component[] components = parametersPanel.getComponents();
        for (Component comp : components) {
            if (comp instanceof JPanel) {
                JPanel sliderContainer = (JPanel) comp;
                JSlider slider = null;

                // Проверяем все слайдеры
                if (sliderContainer.getComponent(0) instanceof JLabel) {
                    String name = ((JLabel) sliderContainer.getComponent(0)).getText();

                    // 1. Параметры, общие для локальной обработки
                    if (name.contains("Размер окна")) {
                        slider = windowSizeSlider;
                        if (selectedMethod.contains("Локальная пороговая")) {
                            sliderContainer.setVisible(true);
                            showParameters = true;
                        } else {
                            sliderContainer.setVisible(false);
                        }
                    }

                    // 2. Параметры для Niblack
                    else if (name.contains("Коэффициент k")) {
                        slider = niblackKSlider;
                        if (selectedMethod.contains("Niblack")) {
                            sliderContainer.setVisible(true);
                            showParameters = true;
                        } else {
                            sliderContainer.setVisible(false);
                        }
                    }

                    // 3. Параметры для Bernsen
                    else if (name.contains("Порог контраста")) {
                        slider = bernsenContrastSlider;
                        if (selectedMethod.contains("Bernsen")) {
                            sliderContainer.setVisible(true);
                            showParameters = true;
                        } else {
                            sliderContainer.setVisible(false);
                        }
                    }

                    // 4. Параметры для Яркости и Контраста (глобальные)
                    else if (name.contains("Контраст (%)") || name.contains("Яркость:")) {
                        if (selectedMethod.equals("Яркость и контраст")) {
                            sliderContainer.setVisible(true);
                            showParameters = true;
                        } else {
                            sliderContainer.setVisible(false);
                        }
                    }
                }
            }
        }

        parametersPanel.setVisible(showParameters);
        revalidate();
        repaint();
    }

    // Вспомогательный метод (оставлен для совместимости, но не используется в новой логике updateParametersVisibility)
    private Component getComponentByName(Container container, String name) {
        for (Component comp : container.getComponents()) {
            if (comp.getName() != null && name.equals(comp.getName())) {
                return comp;
            }
        }
        return null;
    }


    private void createImagePanels() {
        JPanel imagePanel = new JPanel(new GridLayout(1, 2, 10, 5));
        imagePanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        originalImageLabel = new JLabel("Оригинальное изображение", JLabel.CENTER);
        originalImageLabel.setBorder(BorderFactory.createTitledBorder("Оригинал"));

        processedImageLabel = new JLabel("Обработанное изображение", JLabel.CENTER);
        processedImageLabel.setBorder(BorderFactory.createTitledBorder("Результат"));

        imagePanel.add(new JScrollPane(originalImageLabel));
        imagePanel.add(new JScrollPane(processedImageLabel));

        add(imagePanel, BorderLayout.CENTER);
    }

    private void openImage() {
        JFileChooser fileChooser = new JFileChooser();
        String currentDirectory = System.getProperty("user.dir");
        fileChooser.setCurrentDirectory(new File(currentDirectory));

        fileChooser.setFileFilter(new FileNameExtensionFilter(
                "Изображения", "jpg", "jpeg", "png", "bmp", "gif"));

        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try {
                originalImage = ImageIO.read(file);
                processedImage = null;
                displayImage(originalImage, originalImageLabel);
                processedImageLabel.setIcon(null);
                processedImageLabel.setText("Обработанное изображение");
                statusLabel.setText("Изображение загружено: " + file.getName());
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Ошибка загрузки изображения: " + e.getMessage());
            }
        }
    }

    private void applyProcessing() {
        if (originalImage == null) {
            JOptionPane.showMessageDialog(this, "Сначала загрузите изображение");
            return;
        }

        processedImage = processImage(originalImage);
        if (processedImage != null) {
            displayImage(processedImage, processedImageLabel);
            String selectedMethod = (String) methodComboBox.getSelectedItem();
            statusLabel.setText("Обработка применена: " + selectedMethod);
        }
    }

    private BufferedImage processImage(BufferedImage sourceImage) {
        if (sourceImage == null) return null;

        String selectedMethod = (String) methodComboBox.getSelectedItem();

        try {
            switch (selectedMethod) {
                case "Локальная пороговая обработка (Niblack)":
                    statusLabel.setText("Выполняется пороговая обработка (Niblack)...");
                    int niblackSize = windowSizeSlider.getValue();
                    if (niblackSize % 2 == 0) niblackSize++;
                    // *** ЧТЕНИЕ ЗНАЧЕНИЯ ИЗ НОВОГО СЛАЙДЕРА ***
                    double k = niblackKSlider.getValue() / 100.0;
                    return niblackThreshold(sourceImage, niblackSize, k);
                case "Локальная пороговая обработка (Bernsen)":
                    statusLabel.setText("Выполняется пороговая обработка (Bernsen)...");
                    int bernsenSize = windowSizeSlider.getValue();
                    if (bernsenSize % 2 == 0) bernsenSize++;
                    // *** ЧТЕНИЕ ЗНАЧЕНИЯ ИЗ НОВОГО СЛАЙДЕРА ***
                    int contrastThreshold = bernsenContrastSlider.getValue();
                    return bernsenThreshold(sourceImage, bernsenSize, contrastThreshold);
                case "Линейное контрастирование":
                    statusLabel.setText("Выполняется линейное контрастирование (с сохранением цвета)...");
                    return linearContrast(sourceImage);
                case "Яркость и контраст":
                    statusLabel.setText("Выполняется регулировка яркости и контраста...");
                    return brightnessContrast(sourceImage,
                            contrastSlider.getValue() / 100.0, brightnessSlider.getValue());
                default:
                    return sourceImage;
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Ошибка обработки: " + e.getMessage());
            e.printStackTrace();
            return sourceImage;
        }
    }

    // ==================== МЕТОДЫ ОБРАБОТКИ ИЗОБРАЖЕНИЙ ====================

    // *** ОБНОВЛЕННЫЙ метод Niblack с параметром k ***
    private BufferedImage niblackThreshold(BufferedImage image, int windowSize, double k) {
        BufferedImage grayImage = toGrayScale(image);
        BufferedImage result = new BufferedImage(image.getWidth(), image.getHeight(),
                BufferedImage.TYPE_BYTE_BINARY);

        int width = grayImage.getWidth();
        int height = grayImage.getHeight();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                double mean = 0;
                double std = 0;
                int count = 0;

                int startY = Math.max(0, y - windowSize/2);
                int endY = Math.min(height, y + windowSize/2 + 1);
                int startX = Math.max(0, x - windowSize/2);
                int endX = Math.min(width, x + windowSize/2 + 1);

                for (int ny = startY; ny < endY; ny++) {
                    for (int nx = startX; nx < endX; nx++) {
                        int pixel = grayImage.getRGB(nx, ny) & 0xFF;
                        mean += pixel;
                        std += pixel * pixel;
                        count++;
                    }
                }

                if (count > 0) {
                    mean /= count;
                    std = Math.sqrt(Math.max(0, (std / count) - (mean * mean)));

                    // Использование переменного k
                    double threshold = mean + k * std;
                    int currentPixel = grayImage.getRGB(x, y) & 0xFF;

                    result.setRGB(x, y, currentPixel > threshold ? 0xFFFFFF : 0x000000);
                } else {
                    int currentPixel = grayImage.getRGB(x, y) & 0xFF;
                    result.setRGB(x, y, currentPixel > 128 ? 0xFFFFFF : 0x000000);
                }
            }
        }

        return result;
    }

    // *** ОБНОВЛЕННЫЙ метод Bernsen с параметром contrastThreshold ***
    private BufferedImage bernsenThreshold(BufferedImage image, int windowSize, int contrastThreshold) {
        BufferedImage grayImage = toGrayScale(image);
        BufferedImage result = new BufferedImage(image.getWidth(), image.getHeight(),
                BufferedImage.TYPE_BYTE_BINARY);

        int width = grayImage.getWidth();
        int height = grayImage.getHeight();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int min = 255;
                int max = 0;

                int startY = Math.max(0, y - windowSize/2);
                int endY = Math.min(height, y + windowSize/2 + 1);
                int startX = Math.max(0, x - windowSize/2);
                int endX = Math.min(width, x + windowSize/2 + 1);

                for (int ny = startY; ny < endY; ny++) {
                    for (int nx = startX; nx < endX; nx++) {
                        int pixel = grayImage.getRGB(nx, ny) & 0xFF;
                        if (pixel < min) min = pixel;
                        if (pixel > max) max = pixel;
                    }
                }

                int localContrast = max - min;
                int threshold = (min + max) / 2;

                // Использование переменного порога контраста
                if (localContrast < contrastThreshold) {
                    threshold = 128;
                }

                int currentPixel = grayImage.getRGB(x, y) & 0xFF;
                result.setRGB(x, y, currentPixel > threshold ? 0xFFFFFF : 0x000000);
            }
        }

        return result;
    }

    private BufferedImage linearContrast(BufferedImage image) {
        BufferedImage result = new BufferedImage(image.getWidth(), image.getHeight(),
                BufferedImage.TYPE_INT_RGB);

        int width = image.getWidth();
        int height = image.getHeight();

        int minR = 255, maxR = 0;
        int minG = 255, maxG = 0;
        int minB = 255, maxB = 0;

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = image.getRGB(x, y);
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;

                if (r < minR) minR = r; if (r > maxR) maxR = r;
                if (g < minG) minG = g; if (g > maxG) maxG = g;
                if (b < minB) minB = b; if (b > maxB) maxB = b;
            }
        }

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = image.getRGB(x, y);
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;

                int newR = (maxR == minR) ? r : (r - minR) * 255 / (maxR - minR);
                int newG = (maxG == minG) ? g : (g - minG) * 255 / (maxG - minG);
                int newB = (maxB == minB) ? b : (b - minB) * 255 / (maxB - minB);

                newR = Math.max(0, Math.min(255, newR));
                newG = Math.max(0, Math.min(255, newG));
                newB = Math.max(0, Math.min(255, newB));

                result.setRGB(x, y, (newR << 16) | (newG << 8) | newB);
            }
        }

        return result;
    }

    private BufferedImage brightnessContrast(BufferedImage image, double contrast, int brightness) {
        BufferedImage result = new BufferedImage(image.getWidth(), image.getHeight(),
                BufferedImage.TYPE_INT_RGB);

        int width = image.getWidth();
        int height = image.getHeight();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = image.getRGB(x, y);
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;

                r = (int)((r - 128) * contrast + 128 + brightness);
                g = (int)((g - 128) * contrast + 128 + brightness);
                b = (int)((b - 128) * contrast + 128 + brightness);

                r = Math.max(0, Math.min(255, r));
                g = Math.max(0, Math.min(255, g));
                b = Math.max(0, Math.min(255, b));

                result.setRGB(x, y, (r << 16) | (g << 8) | b);
            }
        }

        return result;
    }

    private BufferedImage toGrayScale(BufferedImage image) {
        BufferedImage grayImage = new BufferedImage(image.getWidth(), image.getHeight(),
                BufferedImage.TYPE_BYTE_GRAY);
        Graphics2D g2d = grayImage.createGraphics();
        g2d.drawImage(image, 0, 0, null);
        g2d.dispose();
        return grayImage;
    }

    private void displayImage(BufferedImage image, JLabel label) {
        if (image != null) {
            int maxWidth = 650;
            int maxHeight = 650;
            int imgWidth = image.getWidth();
            int imgHeight = image.getHeight();

            double ratio = Math.min((double)maxWidth / imgWidth, (double)maxHeight / imgHeight);

            int scaledWidth = imgWidth;
            int scaledHeight = imgHeight;

            if (ratio < 1.0) {
                scaledWidth = (int) (imgWidth * ratio);
                scaledHeight = (int) (imgHeight * ratio);
            }

            Image scaledImage = image.getScaledInstance(
                    scaledWidth,
                    scaledHeight,
                    Image.SCALE_SMOOTH);
            ImageIcon icon = new ImageIcon(scaledImage);
            label.setIcon(icon);
            label.setText("");
        }
    }

    private void saveProcessedImage() {
        if (processedImage == null) {
            JOptionPane.showMessageDialog(this, "Нет обработанного изображения для сохранения");
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("PNG изображения", "png"));
        String currentDirectory = System.getProperty("user.dir");
        fileChooser.setCurrentDirectory(new File(currentDirectory));

        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".png")) {
                file = new File(file.getParentFile(), file.getName() + ".png");
            }

            try {
                ImageIO.write(processedImage, "png", file);
                statusLabel.setText("Изображение сохранено: " + file.getName());
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Ошибка сохранения: " + e.getMessage());
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new ImageProcessingApp().setVisible(true);
        });
    }
}