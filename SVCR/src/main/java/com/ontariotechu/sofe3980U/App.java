package com.ontariotechu.sofe3980U;


import java.io.FileReader; 
import java.util.List;

import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;

/**
 * Evaluate Single Variable Continuous Regression
 *
 */
public class App 
{
    static class ModelResult {
		double mse;
		double mae;
		double mare;

		ModelResult(double mse, double mae, double mare) {
			this.mse = mse;
			this.mae = mae;
			this.mare = mare;
		}
	}
    public static ModelResult evaluateModel(String filePath) {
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
        double mseSum = 0.0;
		double maeSum = 0.0;
		double mareSum = 0.0;
		int n = 0;

		double epsilon = 1e-10;

		for (String[] row : allData) {
			double y_true = Double.parseDouble(row[0]);
			double y_predicted = Double.parseDouble(row[1]);

			double error = y_true - y_predicted;

			mseSum += error * error;
			maeSum += Math.abs(error);
			mareSum += Math.abs(error) / (Math.abs(y_true) + epsilon);
			n++;
		}
		
		double mse = mseSum / n;
		double mae = maeSum / n;
		double mare = mareSum / n;

		return new ModelResult(mse, mae, mare);

	}

    public static void main(String[] args)
    {
        ModelResult model1 = evaluateModel("model_1.csv");
        ModelResult model2 = evaluateModel("model_2.csv");
        ModelResult model3 = evaluateModel("model_3.csv");

        if (model1 == null || model2 == null || model3 == null) {
            return;
        }

        System.out.println("for model_1.csv");
        System.out.println("\tMSE =" + model1.mse);
        System.out.println("\tMAE =" + model1.mae);
        System.out.println("\tMARE =" + model1.mare);

        System.out.println("for model_2.csv");
        System.out.println("\tMSE =" + model2.mse);
        System.out.println("\tMAE =" + model2.mae);
        System.out.println("\tMARE =" + model2.mare);

        System.out.println("for model_3.csv");
        System.out.println("\tMSE =" + model3.mse);
        System.out.println("\tMAE =" + model3.mae);
        System.out.println("\tMARE =" + model3.mare);

        String bestMSE = "model_1.csv";
        double minMSE = model1.mse;
        if (model2.mse < minMSE) {
            minMSE = model2.mse;
            bestMSE = "model_2.csv";
        }
        if (model3.mse < minMSE) {
            minMSE = model3.mse;
            bestMSE = "model_3.csv";
        }

        String bestMAE = "model_1.csv";
        double minMAE = model1.mae;
        if (model2.mae < minMAE) {
            minMAE = model2.mae;
            bestMAE = "model_2.csv";
        }
        if (model3.mae < minMAE) {
            minMAE = model3.mae;
            bestMAE = "model_3.csv";
        }

        String bestMARE = "model_1.csv";
        double minMARE = model1.mare;
        if (model2.mare < minMARE) {
            minMARE = model2.mare;
            bestMARE = "model_2.csv";
        }
        if (model3.mare < minMARE) {
            minMARE = model3.mare;
            bestMARE = "model_3.csv";
        }

        System.out.println("According to MSE, The best model is " + bestMSE);
        System.out.println("According to MAE, The best model is " + bestMAE);
        System.out.println("According to MARE, The best model is " + bestMARE);
    }
}