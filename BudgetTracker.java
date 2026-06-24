import java.time.LocalDate;
import java.time.Month;
import java.util.List;
import java.util.ArrayList;
import java.io.BufferedWriter;
import java.io.BufferedReader;
import java.io.FileWriter;
import java.io.FileReader;
import java.io.IOException;

public class BudgetTracker {

    private List<Transaction> transactions;

    public BudgetTracker() {
        this.transactions = new ArrayList<>();
    }

    public void addTransaction(Transaction t) {
        transactions.add(t);
    }

    public double getBalance() {
        return calculateBalance(transactions);
    }

    public double calculateBalance(List<Transaction> transactionList) {
        double balance = 0;
        for (Transaction t : transactionList) {
            if (t.isExpense()) {
                balance -= t.getAmount();
            } else {
                balance += t.getAmount();
            }
        }
        return balance;
    }

    public double getTotalByCategory(Transaction.Category c) {
        double total = 0;
        for (Transaction t : transactions) {
            if (t.getCategory() == c) {
                total += t.getAmount();
            }
        }
        return total;
    }

    public List<Transaction> getTransactionsByMonth(Month month, int year) {
        List<Transaction> result = new ArrayList<>();
        for (Transaction t : transactions) {
            if (t.getDate().getMonth() == month && t.getDate().getYear() == year) {
                result.add(t);
            }
        }
        return result;
    }

    public List<Transaction> getAllTransactions() {
        List<Transaction> copy = new ArrayList<>(transactions);
        return copy;

    }

    public void exportToFile(String filename, List<Transaction> transactionsToExport) throws IOException {
        BufferedWriter writer = new BufferedWriter(new FileWriter(filename));
        for (Transaction t : transactionsToExport) {
            writer.write(t.getAmount() + "," + t.getCategory() + "," + t.getDate() + "," + t.getDescription() + "," + t.isExpense());
            writer.newLine();
        }
        writer.close();
    }

    public void saveToFile(String filename) throws IOException{
        BufferedWriter writer = new BufferedWriter(new FileWriter(filename));
        for (Transaction t: transactions){
            writer.write(t.getAmount() + "," + t.getCategory() + "," + t.getDate() + "," + t.getDescription() + "," + t.isExpense());
            writer.newLine();

        }
        writer.close();
    }

    public void loadFromFile(String filename) throws IOException, InvalidTransactionException{
        BufferedReader reader = new BufferedReader(new FileReader(filename));
        String line;
        while ((line = reader.readLine()) != null){
            String[] parts = line.split(",");
            double amount = Double.parseDouble(parts[0]);
            Transaction.Category category = Transaction.Category.valueOf(parts[1]);
            LocalDate date = LocalDate.parse(parts[2]);
            String description = parts[3];
            boolean isExpense = Boolean.parseBoolean(parts[4]);

            Transaction t = new Transaction(amount,category,date,description,isExpense);
                transactions.add(t);


        }
        reader.close();
    }

}








