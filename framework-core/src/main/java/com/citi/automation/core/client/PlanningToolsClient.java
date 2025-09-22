package com.citi.automation.core.client;

import java.util.Map;

public interface PlanningToolsClient {
    
    CalculationResult calculateRetirement(RetirementInput input);
    CalculationResult calculateSocialSecurity(SocialSecurityInput input);
    CalculationResult calculateProtectedIncome(ProtectedIncomeInput input);
    CalculationResult calculateCreditCardPayoff(CreditCardInput input);
    CalculationResult calculateStudentLoanPayoff(StudentLoanInput input);
    CalculationResult calculatePurchaseGoal(PurchaseGoalInput input);
    CalculationResult calculateExperienceGoal(ExperienceGoalInput input);
    
    boolean navigateToCalculator(String calculatorName);
    boolean verifyDisclaimer();
    void cleanup();
    
    public static class CalculationResult {
        private final boolean success;
        private final String resultText;
        private final Map<String, Object> resultData;
        private final String errorMessage;
        
        public CalculationResult(boolean success, String resultText, Map<String, Object> resultData, String errorMessage) {
            this.success = success;
            this.resultText = resultText;
            this.resultData = resultData;
            this.errorMessage = errorMessage;
        }
        
        public boolean isSuccess() { return success; }
        public String getResultText() { return resultText; }
        public Map<String, Object> getResultData() { return resultData; }
        public String getErrorMessage() { return errorMessage; }
    }
    
    public static class RetirementInput {
        private final int age;
        private final double income;
        private final double savings;
        private final double contributionPercent;
        
        public RetirementInput(int age, double income, double savings, double contributionPercent) {
            this.age = age;
            this.income = income;
            this.savings = savings;
            this.contributionPercent = contributionPercent;
        }
        
        public int getAge() { return age; }
        public double getIncome() { return income; }
        public double getSavings() { return savings; }
        public double getContributionPercent() { return contributionPercent; }
    }
    
    public static class SocialSecurityInput {
        private final int currentAge;
        private final double annualEarnings;
        private final int retirementAge;
        
        public SocialSecurityInput(int currentAge, double annualEarnings, int retirementAge) {
            this.currentAge = currentAge;
            this.annualEarnings = annualEarnings;
            this.retirementAge = retirementAge;
        }
        
        public int getCurrentAge() { return currentAge; }
        public double getAnnualEarnings() { return annualEarnings; }
        public int getRetirementAge() { return retirementAge; }
    }
    
    public static class ProtectedIncomeInput {
        private final double investmentAmount;
        private final int age;
        private final String incomeStartAge;
        
        public ProtectedIncomeInput(double investmentAmount, int age, String incomeStartAge) {
            this.investmentAmount = investmentAmount;
            this.age = age;
            this.incomeStartAge = incomeStartAge;
        }
        
        public double getInvestmentAmount() { return investmentAmount; }
        public int getAge() { return age; }
        public String getIncomeStartAge() { return incomeStartAge; }
    }
    
    public static class LongTermCareInput {
        private final int currentAge;
        private final String careType;
        private final String location;
        
        public LongTermCareInput(int currentAge, String careType, String location) {
            this.currentAge = currentAge;
            this.careType = careType;
            this.location = location;
        }
        
        public int getCurrentAge() { return currentAge; }
        public String getCareType() { return careType; }
        public String getLocation() { return location; }
    }
    
    public static class EmergencyFundInput {
        private final double monthlyExpenses;
        private final double currentSavings;
        private final int targetMonths;
        
        public EmergencyFundInput(double monthlyExpenses, double currentSavings, int targetMonths) {
            this.monthlyExpenses = monthlyExpenses;
            this.currentSavings = currentSavings;
            this.targetMonths = targetMonths;
        }
        
        public double getMonthlyExpenses() { return monthlyExpenses; }
        public double getCurrentSavings() { return currentSavings; }
        public int getTargetMonths() { return targetMonths; }
    }
    
    public static class PurchaseGoalInput {
        private final double targetAmount;
        private final double currentSavings;
        private final double monthlyContribution;
        
        public PurchaseGoalInput(double targetAmount, double currentSavings, double monthlyContribution) {
            this.targetAmount = targetAmount;
            this.currentSavings = currentSavings;
            this.monthlyContribution = monthlyContribution;
        }
        
        public double getTargetAmount() { return targetAmount; }
        public double getCurrentSavings() { return currentSavings; }
        public double getMonthlyContribution() { return monthlyContribution; }
    }
    
    public static class ExperienceGoalInput {
        private final String goalType;
        private final double estimatedCost;
        private final int timeframe;
        
        public ExperienceGoalInput(String goalType, double estimatedCost, int timeframe) {
            this.goalType = goalType;
            this.estimatedCost = estimatedCost;
            this.timeframe = timeframe;
        }
        
        public String getGoalType() { return goalType; }
        public double getEstimatedCost() { return estimatedCost; }
        public int getTimeframe() { return timeframe; }
    }
    
    public static class CreditCardInput {
        private final double currentBalance;
        private final double interestRate;
        private final double minimumPayment;
        
        public CreditCardInput(double currentBalance, double interestRate, double minimumPayment) {
            this.currentBalance = currentBalance;
            this.interestRate = interestRate;
            this.minimumPayment = minimumPayment;
        }
        
        public double getCurrentBalance() { return currentBalance; }
        public double getInterestRate() { return interestRate; }
        public double getMinimumPayment() { return minimumPayment; }
    }
    
    public static class StudentLoanInput {
        private final double loanBalance;
        private final double interestRate;
        private final double monthlyPayment;
        
        public StudentLoanInput(double loanBalance, double interestRate, double monthlyPayment) {
            this.loanBalance = loanBalance;
            this.interestRate = interestRate;
            this.monthlyPayment = monthlyPayment;
        }
        
        public double getLoanBalance() { return loanBalance; }
        public double getInterestRate() { return interestRate; }
        public double getMonthlyPayment() { return monthlyPayment; }
    }
}
