package com.nidan.vitals.service;

import org.springframework.stereotype.Service;

@Service
public class BMICalculatorService {

    public double calculateBMI(double weightKg, double heightCm) {
        double heightMeters = heightCm / 100.0;
        return weightKg / (heightMeters * heightMeters);
    }

    public String getBMICategory(double bmi) {
        if(bmi<18.5){
            return "Underweight";
        }
        else if(bmi<25){
            return "Normal";
        }
        else if(bmi<30){
            return "Overweight";
        }
        else{
            return "Obese";
        }
    }

    public String getBPStatus(int systolic, int diastolic) {
        if(systolic >= 140 || diastolic >= 90){
            return "Hypertension";
        }
        else if(systolic >= 130 && diastolic >= 85){
            return "Elevated";
        }
        else if(systolic >= 120 && diastolic >= 80){
            return "Normal";
        }
        else{
            return "Optimal";
        }
    }

    public String getOverallStatus(String bmiCategory, String bpStatus) {
        if(bmiCategory.equals("Obese") || bpStatus.equals("Hypertension")){
            return "High Risk";
        }
        else if(bmiCategory.equals("Overweight") || bpStatus.equals("Elevated")){
            return "Warning";
        }
        else{
            return "Normal";
        }
    }

    public String getStatusColor(String overallStatus){
        switch (overallStatus){
            case "High Risk":
                return "#dc3545";
            case "Warning":
                return "#ffc107";
            case "Normal":
                return "#28a745";
            default:
                return "#6c757d";
        }
    }
}
