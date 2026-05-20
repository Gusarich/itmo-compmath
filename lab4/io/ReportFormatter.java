package io;

import model.AnalysisResult;
import model.ApproximationDataset;
import model.ApproximationResult;
import model.ApproximationModel;

public final class ReportFormatter {
    public static String formatAnalysis(AnalysisResult analysis) {
        StringBuilder builder = new StringBuilder();
        builder.append("Лабораторная работа 4. Аппроксимация методом наименьших квадратов\n\n");
        appendDataset(builder, analysis.dataset);
        builder.append('\n');

        for (ApproximationResult result : analysis.approximations) {
            appendApproximation(builder, analysis.dataset, result);
            builder.append('\n');
        }

        builder.append("Наилучшая аппроксимирующая функция\n");
        if (analysis.best == null) {
            builder.append("Не найдена: все модели оказались недоступны для заданной таблицы.\n");
        } else {
            builder.append(analysis.best.model.title).append('\n');
            builder.append(analysis.best.formula).append('\n');
            builder.append("Среднеквадратичное отклонение delta = ")
                    .append(InputUtils.formatDouble(analysis.best.standardDeviation)).append('\n');
        }
        return builder.toString();
    }

    public static String formatSummaryValue(double value) {
        return Double.isFinite(value) ? InputUtils.formatDouble(value) : "не определено";
    }

    private static void appendDataset(StringBuilder builder, ApproximationDataset dataset) {
        builder.append("Исходные данные, n = ").append(dataset.size()).append('\n');
        builder.append("i\tx_i\ty_i\n");
        for (int i = 0; i < dataset.size(); i++) {
            builder.append(i + 1).append('\t')
                    .append(InputUtils.formatDouble(dataset.x[i])).append('\t')
                    .append(InputUtils.formatDouble(dataset.y[i])).append('\n');
        }
    }

    private static void appendApproximation(StringBuilder builder, ApproximationDataset dataset, ApproximationResult result) {
        builder.append(result.model.title).append('\n');
        if (!result.valid) {
            builder.append("Модель не рассчитана: ").append(result.note).append('\n');
            return;
        }

        builder.append("Функция: ").append(result.formula).append('\n');
        builder.append("Коэффициенты: ").append(result.coefficientText).append('\n');
        builder.append("Мера отклонения S = ").append(InputUtils.formatDouble(result.deviationMeasure)).append('\n');
        builder.append("Среднеквадратичное отклонение delta = ")
                .append(InputUtils.formatDouble(result.standardDeviation)).append('\n');
        builder.append("Коэффициент детерминации R^2 = ")
                .append(InputUtils.formatDouble(result.determination)).append(". ")
                .append(result.determinationMessage).append('\n');
        if (result.model == ApproximationModel.LINEAR) {
            builder.append("Коэффициент корреляции Пирсона r = ")
                    .append(InputUtils.formatDouble(result.pearsonCorrelation)).append('\n');
        }

        builder.append("i\tx_i\ty_i\tphi(x_i)\tepsilon_i\n");
        for (int i = 0; i < dataset.size(); i++) {
            builder.append(i + 1).append('\t')
                    .append(InputUtils.formatDouble(dataset.x[i])).append('\t')
                    .append(InputUtils.formatDouble(dataset.y[i])).append('\t')
                    .append(InputUtils.formatDouble(result.approximated[i])).append('\t')
                    .append(InputUtils.formatDouble(result.residuals[i])).append('\n');
        }
    }

    private ReportFormatter() {
    }
}
