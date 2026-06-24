import java.io.IOException;
import java.time.LocalDate;
import java.util.Scanner;

public class Main {
    public static void main(String [] args){
        Scanner scn = new Scanner(System.in);
        BudgetTracker tracker = new BudgetTracker();
        boolean continueAdding;


        try {
            tracker.loadFromFile("transactions.csv");
            System.out.println("Loaded " + tracker.getAllTransactions().size() + " existing transaction(s).");
            System.out.println("Starting balance: $" + tracker.getBalance());
        } catch (IOException e) {
            System.out.println("No existing data found — starting fresh.");
        } catch (InvalidTransactionException e) {
        System.out.println("Saved data contains invalid transaction: " + e.getMessage());
    }

        do {
            System.out.print("Enter Amount: ");
            double amount = scn.nextDouble();

            System.out.print("Enter Category(FOOD,RENT,ENTERTAINMENT,TRANSPORTATION,UTILITIES,OTHER): ");
            String categoryInput = scn.next();
            Transaction.Category category = null;
            boolean validCategory = true;
            try {
                category = Transaction.Category.valueOf(categoryInput.toUpperCase());
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid category entered.");
                validCategory = false;
            }

            if(validCategory) {

                System.out.print("Enter Year: ");
                int year = scn.nextInt();
                System.out.print("Enter Month: ");
                int month = scn.nextInt();
                System.out.print("Enter Day: ");
                int day = scn.nextInt();
                LocalDate date = LocalDate.of(year, month, day);

                scn.nextLine();

                System.out.print("Enter Description: ");
                String description = scn.nextLine();


                System.out.print("Is this an expense? (y/n): ");
                String expenseInput = scn.nextLine();
                boolean isExpense = expenseInput.equalsIgnoreCase("y");

                try {
                    Transaction t = new Transaction(amount, category, date, description, isExpense);
                    tracker.addTransaction(t);

                    try {
                        tracker.saveToFile("transactions.csv");
                    } catch (IOException e) {
                        System.out.println("Error saving transaction: " + e.getMessage());
                    }

                    System.out.println();
                    System.out.println("Transaction added: ");
                    System.out.println(t);
                    System.out.println("Current Balance: $" + tracker.getBalance());

                } catch (InvalidTransactionException e) {
                    System.out.println("Could not add transaction: " + e.getMessage());
                }
            }

            System.out.println();
            System.out.print("Add another transaction? (y/n): ");
            String continueInput = scn.nextLine();
            continueAdding = continueInput.equalsIgnoreCase("y");

        } while(continueAdding);











    }
}
