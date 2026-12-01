package org.example;

import java.awt.*;
import java.text.DecimalFormat;
import javax.swing.*;
import javax.swing.border.TitledBorder;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

public class Main {
    private static JFrame frame;
    private static JTabbedPane tabbedPane;
    private static JTextField aField;
    private static JTextField bField;
    private static JTextField epsilonField;
    private static JTextField maxIterationsField;
    private static JPanel mainPanel;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::createAndShowGUI);
    }

    private static void createAndShowGUI() {
        frame = new JFrame("Численное интегрирование методом Ромберга");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1400, 900);
        frame.setLocationRelativeTo(null);

        tabbedPane = new JTabbedPane();
        JPanel controlPanel = createControlPanel();
        updateMainPanel(0.8, 1.2, 1e-8, 15);

        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.add(controlPanel, BorderLayout.NORTH);
        contentPanel.add(tabbedPane, BorderLayout.CENTER);

        frame.add(contentPanel);
        frame.setVisible(true);
    }

    private static JPanel createControlPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(),
                "Параметры интегрирования",
                TitledBorder.LEFT,
                TitledBorder.TOP
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Нижний предел (a):"), gbc);
        gbc.gridx = 1; gbc.gridy = 0;
        aField = new JTextField("0.8", 10);
        panel.add(aField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Верхний предел (b):"), gbc);
        gbc.gridx = 1; gbc.gridy = 1;
        bField = new JTextField("1.2", 10);
        panel.add(bField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Точность (ε):"), gbc);
        gbc.gridx = 1; gbc.gridy = 2;
        epsilonField = new JTextField("1e-8", 10);
        panel.add(epsilonField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Макс. итераций:"), gbc);
        gbc.gridx = 1; gbc.gridy = 3;
        maxIterationsField = new JTextField("15", 10);
        panel.add(maxIterationsField, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton calculateButton = new JButton("Рассчитать");
        calculateButton.addActionListener(e -> calculate());
        panel.add(calculateButton, gbc);

        return panel;
    }

    private static void calculate() {
        try {
            double a = Double.parseDouble(aField.getText());
            double b = Double.parseDouble(bField.getText());
            double epsilon = Double.parseDouble(epsilonField.getText());
            int maxIterations = Integer.parseInt(maxIterationsField.getText());

            if (b <= a) {
                JOptionPane.showMessageDialog(frame, "Верхний предел должен быть больше нижнего предела", "Ошибка", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (epsilon <= 0) {
                JOptionPane.showMessageDialog(frame, "Точность должна быть положительным числом", "Ошибка", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (maxIterations <= 0) {
                JOptionPane.showMessageDialog(frame, "Количество итераций должно быть положительным", "Ошибка", JOptionPane.ERROR_MESSAGE);
                return;
            }

            updateMainPanel(a, b, epsilon, maxIterations);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(frame, "Некорректный формат числа. Проверьте введенные значения", "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void updateMainPanel(double a, double b, double epsilon, int maxIterations) {
        tabbedPane.removeAll();
        RombergIntegrator integrator = new RombergIntegrator();
        RombergIntegrator.IntegrationResult result = integrator.integrate(a, b, epsilon, maxIterations);

        int points = 100;
        double[] x = new double[points];
        double[] y = new double[points];
        double step = (b - a) / (points - 1);
        for (int i = 0; i < points; i++) {
            x[i] = a + i * step;
            y[i] = 1.0 / Math.sqrt(2 * x[i] * x[i] + 1);
        }

        mainPanel = new JPanel(new BorderLayout());
        JPanel chartPanel = createChartPanel(x, y, a, b, result.integralValue);
        mainPanel.add(chartPanel, BorderLayout.NORTH);

        JPanel infoPanel = createInfoPanel(result, a, b);
        mainPanel.add(infoPanel, BorderLayout.CENTER);

        tabbedPane.addTab("График и результаты", mainPanel);

        JPanel formulasPanel = createFormulasPanel(result, a, b);
        tabbedPane.addTab("Формулы метода Ромберга", formulasPanel);

        tabbedPane.revalidate();
        tabbedPane.repaint();
    }

    private static JPanel createChartPanel(double[] x, double[] y, double a, double b, double integralValue) {
        JPanel panel = new JPanel(new BorderLayout());

        XYSeries functionSeries = new XYSeries("f(x) = 1/√(2x² + 1)");
        for (int i = 0; i < x.length; i++) {
            functionSeries.add(x[i], y[i]);
        }

        XYSeries areaSeries = new XYSeries("Область интегрирования");
        int startIdx = 0;
        int endIdx = x.length - 1;
        for (int i = startIdx; i <= endIdx; i++) {
            areaSeries.add(x[i], y[i]);
        }
        areaSeries.add(x[endIdx], 0);
        areaSeries.add(x[startIdx], 0);
        areaSeries.add(x[startIdx], y[startIdx]);

        XYSeriesCollection dataset = new XYSeriesCollection();
        dataset.addSeries(functionSeries);
        dataset.addSeries(areaSeries);

        JFreeChart chart = ChartFactory.createXYLineChart(
                "Интегрирование функции f(x) = 1/√(2x² + 1) на отрезке [" +
                        String.format("%.3f", a) + ", " + String.format("%.3f", b) + "]",
                "x", "f(x)", dataset, PlotOrientation.VERTICAL, true, true, false
        );

        chart.getXYPlot().getRenderer().setSeriesPaint(0, Color.BLUE);
        chart.getXYPlot().getRenderer().setSeriesPaint(1, new Color(255, 0, 0, 100));

        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(800, 400));

        panel.add(chartPanel, BorderLayout.CENTER);
        return panel;
    }

    private static JPanel createInfoPanel(RombergIntegrator.IntegrationResult result, double a, double b) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Информация о вычислениях"));

        JTextArea textArea = new JTextArea();
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        textArea.setMargin(new Insets(10, 10, 10, 10));

        StringBuilder sb = new StringBuilder();
        DecimalFormat df = new DecimalFormat("0.####################");

        sb.append("=== НАЧАЛЬНЫЕ ДАННЫЕ ===\n");
        sb.append("Функция: f(x) = 1/√(2x² + 1)\n");
        sb.append("Отрезок интегрирования: [").append(a).append(", ").append(b).append("]\n");
        sb.append("Точность: ").append(result.epsilon).append("\n");
        sb.append("Максимальное число итераций: ").append(result.maxIterations).append("\n");

        sb.append("=== РЕЗУЛЬТАТ ИНТЕГРИРОВАНИЯ ===\n");
        sb.append("Значение интеграла: ").append(df.format(result.integralValue)).append("\n");
        sb.append("Достигнутая точность: ").append(df.format(result.achievedError)).append("\n");
        sb.append("Количество итераций: ").append(result.iterations).append("\n");
        sb.append("Количество вычислений функции: ").append(result.functionEvaluations).append("\n");

        sb.append("=== КРАТКАЯ ТАБЛИЦА РОМБЕРГА ===\n");
        int rowsToShow = Math.min(result.iterations, 8);
        sb.append(String.format("%-4s", "i\\j"));
        for (int j = 0; j < rowsToShow; j++) {
            sb.append(String.format("%-20s", "j=" + j));
        }
        sb.append("\n");
        sb.append("----------------------------------------------------------------------\n");

        for (int i = 0; i < rowsToShow; i++) {
            sb.append(String.format("%-4d", i));
            for (int j = 0; j <= i && j < rowsToShow; j++) {
                sb.append(String.format("%-20s", df.format(result.rombergTable[i][j])));
            }
            sb.append("\n");
        }

        if (result.iterations > rowsToShow) {
            sb.append("\n... и еще ").append(result.iterations - rowsToShow).append(" строк\n");
        }

        textArea.setText(sb.toString());
        JScrollPane scrollPane = new JScrollPane(textArea);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private static JPanel createFormulasPanel(RombergIntegrator.IntegrationResult result, double a, double b) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Формулы метода Ромберга"));

        JTextArea formulasArea = new JTextArea();
        formulasArea.setEditable(false);
        formulasArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        formulasArea.setMargin(new Insets(10, 10, 10, 10));

        StringBuilder sb = new StringBuilder();
        DecimalFormat df = new DecimalFormat("0.#########");

        sb.append("=== ОБЩИЕ ФОРМУЛЫ МЕТОДА РОМБЕРГА ===\n\n");
        sb.append("1. Правило трапеций (нулевой столбец):\n");
        sb.append(" R(i,0) = (h_i/2) * [f(a) + 2∑f(a + k·h_i) + f(b)]\n");
        sb.append(" где h_i = (b-a)/2^i\n\n");
        sb.append("2. Рекуррентная формула Ромберга:\n");
        sb.append(" R(i,j) = (4^j * R(i,j-1) - R(i-1,j-1)) / (4^j - 1)\n\n");
        sb.append("3. Критерий остановки:\n");
        sb.append(" |R(i,i) - R(i-1,i-1)| < ε\n\n");

        sb.append("=== ВЫЧИСЛЕНИЯ ДЛЯ НАШЕГО СЛУЧАЯ ===\n\n");
        sb.append("Функция: f(x) = 1/√(2x² + 1)\n");
        sb.append("Пределы интегрирования: a = ").append(a).append(", b = ").append(b).append("\n");
        sb.append("Точность: ε = ").append(result.epsilon).append("\n\n");

        for (int i = 0; i < Math.min(3, result.iterations); i++) {
            sb.append("ИТЕРАЦИЯ (i=").append(i).append("):\n");
            double h = (b - a) / Math.pow(2, i);
            sb.append(" h_").append(i).append(" = (").append(b).append(" - ").append(a).append(")/2^").append(i);
            sb.append(" = ").append(df.format(h)).append("\n");

            if (i == 0) {
                sb.append(" R(0,0) = (h₀/2) * [f(").append(a).append(") + f(").append(b).append(")]\n");
                sb.append(" = ").append(df.format(result.rombergTable[0][0])).append("\n");
            } else {
                sb.append(" R(").append(i).append(",0) = ").append(df.format(result.rombergTable[i][0])).append("\n");
                for (int j = 1; j <= i; j++) {
                    sb.append(" R(").append(i).append(",").append(j).append(") = (4^").append(j);
                    sb.append(" * R(").append(i).append(",").append(j - 1).append(") - R(").append(i - 1).append(",").append(j - 1);
                    sb.append(")) / (4^").append(j).append(" - 1)\n");
                    sb.append(" = ").append(df.format(result.rombergTable[i][j])).append("\n");
                }
            }
            sb.append("\n");
        }

        sb.append("ФИНАЛЬНЫЙ РЕЗУЛЬТАТ:\n");
        sb.append(" I ≈ R(").append(result.iterations - 1).append(",").append(result.iterations - 1).append(") = ");
        sb.append(df.format(result.integralValue)).append("\n");
        sb.append(" Достигнутая погрешность: ").append(df.format(result.achievedError)).append("\n");
        sb.append(" Количество итераций: ").append(result.iterations).append("\n");

        sb.append("\nПРОВЕРКА: Аналитическое решение для сравнения\n");
        sb.append(" ∫(1/√(2x²+1))dx = (1/√2)·ln|x√2 + √(2x²+1)| + C\n");

        double analyticalValue = (Math.log(b * Math.sqrt(2) + Math.sqrt(2 * b * b + 1)) -
                Math.log(a * Math.sqrt(2) + Math.sqrt(2 * a * a + 1))) / Math.sqrt(2);

        sb.append(" Приближенное значение аналитического решения: ").append(df.format(analyticalValue)).append("\n");

        formulasArea.setText(sb.toString());
        JScrollPane scrollPane = new JScrollPane(formulasArea);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }
}