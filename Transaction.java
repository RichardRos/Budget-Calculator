import java.time.LocalDate;

public class Transaction {

    public enum Category {
        FOOD, RENT, ENTERTAINMENT, TRANSPORTATION, UTILITIES, OTHER
    }

    private double amount;
    private Category category;
    private LocalDate date;
    private String description;
    private boolean isExpense;


    public Transaction(double amount, Category category, LocalDate date, String description, boolean isExpense) throws InvalidTransactionException {
        if (amount < 0) {
            throw new InvalidTransactionException("Amount cannot be negative.");
        }
        if (description == null || description.trim().isEmpty()) {
            throw new InvalidTransactionException("Description cannot be empty.");
        }
        if (category == null) {
            throw new InvalidTransactionException("Category must be selected.");
        }
        if (date == null) {
            throw new InvalidTransactionException("Date must be selected.");
        }

        this.amount = amount;
        this.category = category;
        this.date = date;
        this.description = description;
        this.isExpense = isExpense;
    }

    public double getAmount(){
        return amount;
    }

    public Category getCategory(){
        return category;
    }

    public LocalDate getDate(){
        return date;
    }

    public String getDescription(){
        return description;
    }

    public boolean isExpense(){
        return isExpense;
    }

    @Override
    public String toString(){
        String type = isExpense ? "Expense" : "Income";
            return "$" +this.amount + " | " + this.date + " | " + this.description + " | " + this.category + " | " + type;
    }
}
