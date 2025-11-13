import javax.swing.*;
import javax.swing.colorchooser.AbstractColorChooserPanel;
import javax.swing.event.ChangeListener;
import java.awt.*;
import java.awt.event.*;
import java.text.DecimalFormat;

public class ColorConverterFullApp extends JFrame {
    private boolean updating = false;

    // RGB
    private final JSlider rSlider = new JSlider(0, 255, 255);
    private final JSlider gSlider = new JSlider(0, 255, 255);
    private final JSlider bSlider = new JSlider(0, 255, 255);
    private final JTextField rField = new JTextField("255");
    private final JTextField gField = new JTextField("255");
    private final JTextField bField = new JTextField("255");

    // CMYK (0–100)
    private final JSlider cSlider = new JSlider(0, 100, 0);
    private final JSlider mSlider = new JSlider(0, 100, 0);
    private final JSlider ySlider = new JSlider(0, 100, 0);
    private final JSlider kSlider = new JSlider(0, 100, 0);
    private final JTextField cField = new JTextField("0");
    private final JTextField mField = new JTextField("0");
    private final JTextField yField = new JTextField("0");
    private final JTextField kField = new JTextField("0");

    // HLS
    private final JSlider hSlider = new JSlider(0, 360, 0);
    private final JSlider lSlider = new JSlider(0, 100, 100);
    private final JSlider sSlider = new JSlider(0, 100, 0);
    private final JTextField hField = new JTextField("0");
    private final JTextField lField = new JTextField("100");
    private final JTextField sField = new JTextField("0");

    private final JPanel colorPreview = new JPanel();
    private final JColorChooser colorChooser = new JColorChooser();

    public ColorConverterFullApp() {
        super("CMYK–RGB–HLS Color Converter");

        setLayout(new BorderLayout(10, 10));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Создаем панели
        JPanel rgbPanel = createColorPanel("RGB", rSlider, rField, gSlider, gField, bSlider, bField);
        JPanel cmykPanel = createColorPanel("CMYK", cSlider, cField, mSlider, mField, ySlider, yField, kSlider, kField);
        JPanel hlsPanel = createColorPanel("HLS", hSlider, hField, lSlider, lField, sSlider, sField);

        // Настройка превью
        colorPreview.setPreferredSize(new Dimension(250, 250)); // увеличенное превью
        colorPreview.setBackground(Color.WHITE);
        colorPreview.setBorder(BorderFactory.createTitledBorder("Preview"));

        JPanel leftPanel = new JPanel(new GridLayout(3, 1, 10, 10));
        leftPanel.add(rgbPanel);
        leftPanel.add(cmykPanel);
        leftPanel.add(hlsPanel);

        // Настройка палитры только с вкладкой Swatches
        AbstractColorChooserPanel[] panels = colorChooser.getChooserPanels();
        for (AbstractColorChooserPanel panel : panels) {
            if (!panel.getDisplayName().equals("Swatches")) {
                colorChooser.removeChooserPanel(panel);
            }
        }

        JPanel rightPanel = new JPanel(new BorderLayout(5, 5));
        rightPanel.add(colorPreview, BorderLayout.NORTH);
        rightPanel.add(colorChooser, BorderLayout.CENTER);

        add(leftPanel, BorderLayout.CENTER);
        add(rightPanel, BorderLayout.EAST);

        addRGBListeners();
        addCMYKListeners();
        addHLSListeners();
        addColorChooserListener();

        setSize(1000, 600);
        setResizable(false);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JPanel createColorPanel(String title, Object... comps) {
        JPanel panel = new JPanel(new GridLayout(comps.length / 2, 3, 5, 5));
        panel.setBorder(BorderFactory.createTitledBorder(title));
        for (int i = 0; i < comps.length; i += 2) {
            JSlider s = (JSlider) comps[i];
            JTextField f = (JTextField) comps[i + 1];
            String label = switch (title) {
                case "RGB" -> new String[]{"R", "G", "B"}[i / 2];
                case "CMYK" -> new String[]{"C", "M", "Y", "K"}[i / 2];
                case "HLS" -> new String[]{"H", "L", "S"}[i / 2];
                default -> "?";
            };
            panel.add(new JLabel(label + ":"));
            panel.add(s);
            panel.add(f);
        }
        return panel;
    }

    // === RGB ===
    private void addRGBListeners() {
        ChangeListener rgbSliderListener = e -> {
            if (updating) return;
            updating = true;
            updateFromRGB();
            updating = false;
        };
        rSlider.addChangeListener(rgbSliderListener);
        gSlider.addChangeListener(rgbSliderListener);
        bSlider.addChangeListener(rgbSliderListener);

        ActionListener rgbFieldListener = e -> {
            if (updating) return;
            updating = true;
            try {
                int r = clamp(Integer.parseInt(rField.getText()), 0, 255);
                int g = clamp(Integer.parseInt(gField.getText()), 0, 255);
                int b = clamp(Integer.parseInt(bField.getText()), 0, 255);
                rSlider.setValue(r);
                gSlider.setValue(g);
                bSlider.setValue(b);
                updateFromRGB();
            } catch (NumberFormatException ignored) {}
            updating = false;
        };
        rField.addActionListener(rgbFieldListener);
        gField.addActionListener(rgbFieldListener);
        bField.addActionListener(rgbFieldListener);
    }

    // === CMYK ===
    private void addCMYKListeners() {
        ChangeListener cmykSliderListener = e -> {
            if (updating) return;
            updating = true;
            updateFromCMYK();
            updating = false;
        };
        cSlider.addChangeListener(cmykSliderListener);
        mSlider.addChangeListener(cmykSliderListener);
        ySlider.addChangeListener(cmykSliderListener);
        kSlider.addChangeListener(cmykSliderListener);

        ActionListener cmykFieldListener = e -> {
            if (updating) return;
            updating = true;
            try {
                double c = clamp(parseDoubleSafe(cField.getText()), 0, 100);
                double m = clamp(parseDoubleSafe(mField.getText()), 0, 100);
                double y = clamp(parseDoubleSafe(yField.getText()), 0, 100);
                double k = clamp(parseDoubleSafe(kField.getText()), 0, 100);

                cSlider.setValue((int) c);
                mSlider.setValue((int) m);
                ySlider.setValue((int) y);
                kSlider.setValue((int) k);

                updateFromCMYK();
            } catch (NumberFormatException ignored) {}
            updating = false;
        };
        cField.addActionListener(cmykFieldListener);
        mField.addActionListener(cmykFieldListener);
        yField.addActionListener(cmykFieldListener);
        kField.addActionListener(cmykFieldListener);
    }

    // === HLS ===
    private void addHLSListeners() {
        ChangeListener hlsSliderListener = e -> {
            if (updating) return;
            updating = true;
            updateFromHLS();
            updating = false;
        };
        hSlider.addChangeListener(hlsSliderListener);
        lSlider.addChangeListener(hlsSliderListener);
        sSlider.addChangeListener(hlsSliderListener);

        ActionListener hlsFieldListener = e -> {
            if (updating) return;
            updating = true;
            try {
                double h = clamp(parseDoubleSafe(hField.getText()), 0, 360);
                double l = clamp(parseDoubleSafe(lField.getText()), 0, 100);
                double s = clamp(parseDoubleSafe(sField.getText()), 0, 100);
                hSlider.setValue((int) h);
                lSlider.setValue((int) l);
                sSlider.setValue((int) s);
                updateFromHLS();
            } catch (NumberFormatException ignored) {}
            updating = false;
        };
        hField.addActionListener(hlsFieldListener);
        lField.addActionListener(hlsFieldListener);
        sField.addActionListener(hlsFieldListener);
    }

    // === Палитра ===
    private void addColorChooserListener() {
        colorChooser.getSelectionModel().addChangeListener(e -> {
            if (updating) return;
            updating = true;
            Color newColor = colorChooser.getColor();
            rSlider.setValue(newColor.getRed());
            gSlider.setValue(newColor.getGreen());
            bSlider.setValue(newColor.getBlue());
            updateFromRGB();
            updating = false;
        });
    }

    // === Преобразования ===
    private void updateFromRGB() {
        int r = rSlider.getValue();
        int g = gSlider.getValue();
        int b = bSlider.getValue();

        rField.setText(String.valueOf(r));
        gField.setText(String.valueOf(g));
        bField.setText(String.valueOf(b));
        colorPreview.setBackground(new Color(r, g, b));
        colorChooser.setColor(new Color(r, g, b));

        double[] cmyk = rgbToCmyk(r, g, b);
        setCMYKWithoutTrigger(cmyk);

        double[] hls = rgbToHls(r, g, b);
        setHLSWithoutTrigger(hls);
    }

    private void updateFromCMYK() {
        double c = cSlider.getValue() / 100.0;
        double m = mSlider.getValue() / 100.0;
        double y = ySlider.getValue() / 100.0;
        double k = kSlider.getValue() / 100.0;

        cField.setText(String.valueOf(cSlider.getValue()));
        mField.setText(String.valueOf(mSlider.getValue()));
        yField.setText(String.valueOf(ySlider.getValue()));
        kField.setText(String.valueOf(kSlider.getValue()));

        int[] rgb = cmykToRgb(c, m, y, k);

        rSlider.setValue(rgb[0]);
        gSlider.setValue(rgb[1]);
        bSlider.setValue(rgb[2]);
        rField.setText(String.valueOf(rgb[0]));
        gField.setText(String.valueOf(rgb[1]));
        bField.setText(String.valueOf(rgb[2]));

        colorPreview.setBackground(new Color(rgb[0], rgb[1], rgb[2]));
        colorChooser.setColor(new Color(rgb[0], rgb[1], rgb[2]));

        double[] hls = rgbToHls(rgb[0], rgb[1], rgb[2]);
        setHLSWithoutTrigger(hls);
    }

    private void updateFromHLS() {
        double h = hSlider.getValue();
        double l = lSlider.getValue() / 100.0;
        double s = sSlider.getValue() / 100.0;

        hField.setText(String.valueOf(hSlider.getValue()));
        lField.setText(String.valueOf(lSlider.getValue()));
        sField.setText(String.valueOf(sSlider.getValue()));

        int[] rgb = hlsToRgb(h, l, s);

        rSlider.setValue(rgb[0]);
        gSlider.setValue(rgb[1]);
        bSlider.setValue(rgb[2]);
        rField.setText(String.valueOf(rgb[0]));
        gField.setText(String.valueOf(rgb[1]));
        bField.setText(String.valueOf(rgb[2]));

        colorPreview.setBackground(new Color(rgb[0], rgb[1], rgb[2]));
        colorChooser.setColor(new Color(rgb[0], rgb[1], rgb[2]));

        double[] cmyk = rgbToCmyk(rgb[0], rgb[1], rgb[2]);
        setCMYKWithoutTrigger(cmyk);
    }

    private void setCMYKWithoutTrigger(double[] cmyk) {
        cSlider.setValue((int) Math.round(cmyk[0] * 100));
        mSlider.setValue((int) Math.round(cmyk[1] * 100));
        ySlider.setValue((int) Math.round(cmyk[2] * 100));
        kSlider.setValue((int) Math.round(cmyk[3] * 100));
        cField.setText(String.valueOf(cSlider.getValue()));
        mField.setText(String.valueOf(mSlider.getValue()));
        yField.setText(String.valueOf(ySlider.getValue()));
        kField.setText(String.valueOf(kSlider.getValue()));
    }

    private void setHLSWithoutTrigger(double[] hls) {
        hSlider.setValue((int) Math.round(hls[0]));
        lSlider.setValue((int) Math.round(hls[1] * 100));
        sSlider.setValue((int) Math.round(hls[2] * 100));
        hField.setText(String.valueOf(hSlider.getValue()));
        lField.setText(String.valueOf(lSlider.getValue()));
        sField.setText(String.valueOf(sSlider.getValue()));
    }

    private int clamp(int val, int min, int max) {
        return Math.max(min, Math.min(max, val));
    }

    private double clamp(double val, double min, double max) {
        return Math.max(min, Math.min(max, val));
    }

    private double parseDoubleSafe(String text) {
        try { return Double.parseDouble(text); }
        catch (NumberFormatException e) { return 0; }
    }

    // === RGB ↔ CMYK ===
    private double[] rgbToCmyk(int r, int g, int b) {
        double rf = r / 255.0;
        double gf = g / 255.0;
        double bf = b / 255.0;
        double k = 1 - Math.max(Math.max(rf, gf), bf);
        double c = (1 - rf - k) / (1 - k);
        double m = (1 - gf - k) / (1 - k);
        double y = (1 - bf - k) / (1 - k);
        if (k == 1.0) c = m = y = 0;
        return new double[]{c, m, y, k};
    }

    private int[] cmykToRgb(double c, double m, double y, double k) {
        int r = (int) Math.round(255 * (1 - c) * (1 - k));
        int g = (int) Math.round(255 * (1 - m) * (1 - k));
        int b = (int) Math.round(255 * (1 - y) * (1 - k));
        return new int[]{r, g, b};
    }

    // === RGB ↔ HLS ===
    private double[] rgbToHls(int r, int g, int b) {
        double rf = r / 255.0;
        double gf = g / 255.0;
        double bf = b / 255.0;

        double max = Math.max(rf, Math.max(gf, bf));
        double min = Math.min(rf, Math.min(gf, bf));
        double l = (max + min) / 2.0;

        double h, s;
        if (max == min) {
            h = s = 0;
        } else {
            double d = max - min;
            s = l > 0.5 ? d / (2.0 - max - min) : d / (max + min);
            if (max == rf) h = ((gf - bf) / d + (gf < bf ? 6 : 0)) * 60;
            else if (max == gf) h = ((bf - rf) / d + 2) * 60;
            else h = ((rf - gf) / d + 4) * 60;
        }
        return new double[]{h, l, s};
    }

    private int[] hlsToRgb(double h, double l, double s) {
        double r, g, b;

        if (s == 0) r = g = b = l;
        else {
            double q = l < 0.5 ? l * (1 + s) : l + s - l * s;
            double p = 2 * l - q;
            double hk = h / 360.0;

            double[] t = new double[]{hk + 1.0 / 3, hk, hk - 1.0 / 3};
            double[] rgb = new double[3];
            for (int i = 0; i < 3; i++) {
                if (t[i] < 0) t[i] += 1;
                if (t[i] > 1) t[i] -= 1;
                if (t[i] < 1.0 / 6) rgb[i] = p + (q - p) * 6 * t[i];
                else if (t[i] < 1.0 / 2) rgb[i] = q;
                else if (t[i] < 2.0 / 3) rgb[i] = p + (q - p) * (2.0 / 3 - t[i]) * 6;
                else rgb[i] = p;
            }
            r = rgb[0]; g = rgb[1]; b = rgb[2];
        }
        return new int[]{(int) Math.round(r * 255), (int) Math.round(g * 255), (int) Math.round(b * 255)};
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ColorConverterFullApp::new);
    }
}
