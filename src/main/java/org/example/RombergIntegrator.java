package org.example;

import java.text.DecimalFormat;

public class RombergIntegrator {

    // Внутренний класс для хранения результатов интегрирования
    public static class IntegrationResult {
        public double integralValue;       // Вычисленное значение интеграла
        public double achievedError;        // Достигнутая погрешность вычислений
        public int iterations;              // Количество выполненных итераций
        public int functionEvaluations;     // Количество вычислений функции
        public double epsilon;              // Требуемая точность
        public int maxIterations;           // Максимальное число итераций
        public double[][] rombergTable;     // Треугольная таблица Ромберга

        public IntegrationResult(double integralValue, double achievedError, int iterations,
                                 int functionEvaluations, double epsilon, int maxIterations, double[][] rombergTable) {
            this.integralValue = integralValue;
            this.achievedError = achievedError;
            this.iterations = iterations;
            this.functionEvaluations = functionEvaluations;
            this.epsilon = epsilon;
            this.maxIterations = maxIterations;
            this.rombergTable = rombergTable;
        }
    }

    // Интегрируемая функция: f(x) = 1/√(2x² + 1)
    private double function(double x) {
        return 1.0 / Math.sqrt(2 * x * x + 1);
    }

    // Основной метод численного интегрирования методом Ромберга
    public IntegrationResult integrate(double a, double b, double epsilon, int maxIterations) {
        double[][] R = new double[maxIterations][maxIterations]; // Таблица Ромберга
        int functionEvaluations = 0; // Счетчик вычислений функции

        // Первое приближение по правилу трапеций с одним интервалом
        double h = b - a; // Начальный шаг
        R[0][0] = h * (function(a) + function(b)) / 2.0;
        functionEvaluations += 2;

        int iterations = 1;
        double error = Double.MAX_VALUE;

        // Основной цикл метода Ромберга
        for (int i = 1; i < maxIterations; i++) {
            h /= 2.0;
            double sum = 0.0;
            int steps = (int) Math.pow(2, i - 1);

            for (int k = 1; k <= steps; k++) {
                double x = a + (2 * k - 1) * h;
                sum += function(x);
                functionEvaluations++;
            }

            // Рекуррентная формула для первого столбца (правило трапеций)
            R[i][0] = 0.5 * R[i - 1][0] + h * sum;

            // Заполнение остальных столбцов по формуле экстраполяции Ромберга
            for (int j = 1; j <= i; j++) {
                R[i][j] = (Math.pow(4, j) * R[i][j - 1] - R[i - 1][j - 1]) / (Math.pow(4, j) - 1);
            }

            // Оценка погрешности как разности диагональных элементов
            if (i > 0) {
                error = Math.abs(R[i][i] - R[i - 1][i - 1]);
            }

            iterations = i + 1;

            // Критерий остановки
            if (error < epsilon) {
                break;
            }
        }

        // Создаем компактную треугольную таблицу результатов
        double[][] resultTable = new double[iterations][];
        for (int i = 0; i < iterations; i++) {
            resultTable[i] = new double[i + 1];
            for (int j = 0; j <= i; j++) {
                resultTable[i][j] = R[i][j];
            }
        }

        return new IntegrationResult(R[iterations - 1][iterations - 1], error,
                iterations, functionEvaluations, epsilon,
                maxIterations, resultTable);
    }

    // Вспомогательный метод для вывода таблицы Ромберга в консоль
    public void printRombergTable(double[][] table) {
        DecimalFormat df = new DecimalFormat("0.##########");
        System.out.println("Таблица Ромберга:");
        System.out.print(String.format("%-6s", "i\\j"));
        for (int j = 0; j < table.length; j++) {
            System.out.print(String.format("%-20s", "j=" + j));
        }
        System.out.println();
        System.out.println("---------------------------------------------------------------");

        for (int i = 0; i < table.length; i++) {
            System.out.print(String.format("%-6s", "i=" + i));
            for (int j = 0; j <= i; j++) {
                System.out.print(String.format("%-20s", df.format(table[i][j])));
            }
            System.out.println();
        }
    }
}