package com.ontariotechu.sofe3980U;

import java.io.FileReader;
import java.util.List;

import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;

/**
 * Evaluate Single Variable Binary Regression
 *
 */
public class App 
{
    static class ModelResult {
        double bce;
        int tp;
        int fp;
        int tn;
        int fn;
        double accuracy;
        double precision;
        double recall;
        double f1;
        double auc;

        ModelResult(double bce, int tp, int fp, int tn, int fn,
                    double accuracy, double precision, double recall,
                    double f1, double auc) {
            this.bce = bce;
            this.tp = tp;
            this.fp = fp;
            this.tn = tn;
            this.fn = fn;
            this.accuracy = accuracy;
            this.precision = precision;
            this.recall = recall;
            this.f1 = f1;
            this.auc = auc;
        }
    }

    public static ModelResult evaluateModel(String filePath)
    {
        FileReader filereader;
        List<String[]> allData;

        try {
            filereader = new FileReader(filePath);
            CSVReader csvReader = new CSVReaderBuilder(filereader).withSkipLines(1).build();
            allData = csvReader.readAll();
        }
        catch(Exception e) {
            System.out.println("Error reading the CSV file: " + filePath);
            return null;
        }

        int n = allData.size();
        int[] yTrue = new int[n];
        double[] yPred = new double[n];

        double bceSum = 0.0;
        double epsilon = 1e-15;

        int tp = 0, fp = 0, tn = 0, fn = 0;
        int positives = 0, negatives = 0;

        for (int i = 0; i < n; i++) {
            String[] row = allData.get(i);

            int y_true = Integer.parseInt(row[0]);
            double y_predicted = Double.parseDouble(row[1]);

            yTrue[i] = y_true;
            yPred[i] = y_predicted;

            double p = Math.max(epsilon, Math.min(1.0 - epsilon, y_predicted));
            bceSum += y_true * Math.log(p) + (1 - y_true) * Math.log(1 - p);

            int predictedClass = (y_predicted >= 0.5) ? 1 : 0;

            if (y_true == 1) {
                positives++;
            } else {
                negatives++;
            }

            if (y_true == 1 && predictedClass == 1) tp++;
            if (y_true == 0 && predictedClass == 1) fp++;
            if (y_true == 0 && predictedClass == 0) tn++;
            if (y_true == 1 && predictedClass == 0) fn++;
        }

        double bce = -bceSum / n;
        double accuracy = (tp + tn) / (double)(tp + tn + fp + fn);
        double precision = (tp + fp == 0) ? 0.0 : tp / (double)(tp + fp);
        double recall = (tp + fn == 0) ? 0.0 : tp / (double)(tp + fn);
        double f1 = (precision + recall == 0) ? 0.0 : 2 * precision * recall / (precision + recall);

        double[] fpr = new double[101];
        double[] tpr = new double[101];

        for (int i = 0; i <= 100; i++) {
            double threshold = i / 100.0;

            int rocTP = 0;
            int rocFP = 0;

            for (int j = 0; j < n; j++) {
                int predictedClass = (yPred[j] >= threshold) ? 1 : 0;

                if (yTrue[j] == 1 && predictedClass == 1) rocTP++;
                if (yTrue[j] == 0 && predictedClass == 1) rocFP++;
            }

            tpr[i] = (positives == 0) ? 0.0 : rocTP / (double) positives;
            fpr[i] = (negatives == 0) ? 0.0 : rocFP / (double) negatives;
        }

        double auc = 0.0;
        for (int i = 1; i <= 100; i++) {
            auc += (tpr[i - 1] + tpr[i]) * Math.abs(fpr[i - 1] - fpr[i]) / 2.0;
        }

        return new ModelResult(bce, tp, fp, tn, fn, accuracy, precision, recall, f1, auc);
    }

    public static void printModelResult(String fileName, ModelResult result) {
        System.out.println("For " + fileName + ":");
        System.out.println("\tBCE = " + result.bce);
        System.out.println("\tConfusion Matrix =");
        System.out.println("\t\t\tPredicted Positive\tPredicted Negative");
        System.out.println("\tActual Positive\t\t" + result.tp + "\t\t\t" + result.fn);
        System.out.println("\tActual Negative\t\t" + result.fp + "\t\t\t" + result.tn);
        System.out.println("\tAccuracy = " + result.accuracy);
        System.out.println("\tPrecision = " + result.precision);
        System.out.println("\tRecall = " + result.recall);
        System.out.println("\tF1 score = " + result.f1);
        System.out.println("\tAUC-ROC = " + result.auc);
    }

    public static void main(String[] args)
    {
        ModelResult model1 = evaluateModel("model_1.csv");
        ModelResult model2 = evaluateModel("model_2.csv");
        ModelResult model3 = evaluateModel("model_3.csv");

        if (model1 == null || model2 == null || model3 == null) {
            return;
        }

        printModelResult("model_1.csv", model1);
        printModelResult("model_2.csv", model2);
        printModelResult("model_3.csv", model3);

        String bestBCE = "model_1.csv";
        double minBCE = model1.bce;
        if (model2.bce < minBCE) {
            minBCE = model2.bce;
            bestBCE = "model_2.csv";
        }
        if (model3.bce < minBCE) {
            minBCE = model3.bce;
            bestBCE = "model_3.csv";
        }

        String bestAccuracy = "model_1.csv";
        double maxAccuracy = model1.accuracy;
        if (model2.accuracy > maxAccuracy) {
            maxAccuracy = model2.accuracy;
            bestAccuracy = "model_2.csv";
        }
        if (model3.accuracy > maxAccuracy) {
            maxAccuracy = model3.accuracy;
            bestAccuracy = "model_3.csv";
        }

        String bestPrecision = "model_1.csv";
        double maxPrecision = model1.precision;
        if (model2.precision > maxPrecision) {
            maxPrecision = model2.precision;
            bestPrecision = "model_2.csv";
        }
        if (model3.precision > maxPrecision) {
            maxPrecision = model3.precision;
            bestPrecision = "model_3.csv";
        }

        String bestRecall = "model_1.csv";
        double maxRecall = model1.recall;
        if (model2.recall > maxRecall) {
            maxRecall = model2.recall;
            bestRecall = "model_2.csv";
        }
        if (model3.recall > maxRecall) {
            maxRecall = model3.recall;
            bestRecall = "model_3.csv";
        }

        String bestF1 = "model_1.csv";
        double maxF1 = model1.f1;
        if (model2.f1 > maxF1) {
            maxF1 = model2.f1;
            bestF1 = "model_2.csv";
        }
        if (model3.f1 > maxF1) {
            maxF1 = model3.f1;
            bestF1 = "model_3.csv";
        }

        String bestAUC = "model_1.csv";
        double maxAUC = model1.auc;
        if (model2.auc > maxAUC) {
            maxAUC = model2.auc;
            bestAUC = "model_2.csv";
        }
        if (model3.auc > maxAUC) {
            maxAUC = model3.auc;
            bestAUC = "model_3.csv";
        }

        System.out.println("According to BCE, the best model is " + bestBCE);
        System.out.println("According to Accuracy, the best model is " + bestAccuracy);
        System.out.println("According to Precision, the best model is " + bestPrecision);
        System.out.println("According to Recall, the best model is " + bestRecall);
        System.out.println("According to F1 score, the best model is " + bestF1);
        System.out.println("According to AUC-ROC, the best model is " + bestAUC);
    }
}