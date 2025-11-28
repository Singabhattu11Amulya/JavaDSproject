package expensetracker;
import javax.swing.*; 
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.time.LocalDate;
import java.util.*;
import com.toedter.calendar.JDateChooser;

// ------------------ Expense Class ------------------
class Expense {
    String category;
    double amount;
    LocalDate date;
    String description;

    Expense(String category, double amount, LocalDate date, String description) {
        this.category = category;
        this.amount = amount;
        this.date = date;
        this.description = description;
    }

    @Override
    public String toString() {
        return date + " | " + category + " | ₹" + amount + " | " + description;
    }
}

// ------------------ Manager ------------------
class ExpenseManager {
    HashMap<String, ArrayList<Expense>> categoryMap = new HashMap<>();
    ArrayList<Expense> allExpenses = new ArrayList<>();
    PriorityQueue<Expense> maxExpensePQ =
            new PriorityQueue<>((a, b) -> Double.compare(b.amount, a.amount));

    public void addExpense(String category, double amount, String desc, LocalDate date) {
        Expense e = new Expense(category, amount, date, desc);
        allExpenses.add(e);
        maxExpensePQ.add(e);
        categoryMap.putIfAbsent(category, new ArrayList<>());
        categoryMap.get(category).add(e);
    }

    public double getTotal() {
        double sum = 0;
        for (Expense e : allExpenses) sum += e.amount;
        return sum;
    }

    public Expense getMaxExpense() {
        return maxExpensePQ.peek();
    }

    public ArrayList<Expense> getExpensesByMonth(int month, int year) {
        ArrayList<Expense> result = new ArrayList<>();
        for (Expense e : allExpenses) {
            if (e.date.getMonthValue() == month && e.date.getYear() == year) {
                result.add(e);
            }
        }
        return result;
    }
}

// ------------------ GUI Class ------------------
public class ExpenseTracker {

    public static void main(String[] args) {
        ExpenseManager manager = new ExpenseManager();

        JFrame f = new JFrame("Expense Tracker");
        f.setSize(900, 650);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setLayout(new BorderLayout());

        // TOP FORM
        JPanel form = new JPanel(new GridLayout(5, 2, 5, 5));
        String[] categories = {
                "Food & Dining", "Shopping", "Transportation", "Entertainment",
                "Bills & Utilities", "Healthcare", "Others"
        };

        JComboBox<String> categoryCombo = new JComboBox<>(categories);
        categoryCombo.setSelectedItem(null);
        categoryCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected,
                                                          boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);
                if (value == null && index == -1) {
                    lbl.setText("Select Category");
                    lbl.setForeground(Color.GRAY);
                } else {
                    lbl.setForeground(Color.BLACK);
                }
                return lbl;
            }
        });

        JTextField amountField = new JTextField();
        JTextField descriptionField = new JTextField();
        JDateChooser dateChooser = new JDateChooser();
        dateChooser.setDateFormatString("yyyy-MM-dd");
        JButton addBtn = new JButton("Add Expense");

        form.add(new JLabel("Category:")); form.add(categoryCombo);
        form.add(new JLabel("Amount:")); form.add(amountField);
        form.add(new JLabel("Description:")); form.add(descriptionField);
        form.add(new JLabel("Pick Date:")); form.add(dateChooser);
        form.add(addBtn);

        f.add(form, BorderLayout.NORTH);

        // TABLE WITHOUT HEADERS INITIALLY
        String[] cols = {"Date", "Category", "Amount", "Description"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        JTable table = new JTable(model);
        
        // Get and style the header
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Arial", Font.BOLD, 16));
        header.setBackground(new Color(70, 130, 180));
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(header.getWidth(), 35));
        
        // Configure table appearance
        table.setRowHeight(25);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.setTableHeader(null); // Remove header from table initially
        
        JScrollPane scroll = new JScrollPane(table);
        f.add(scroll, BorderLayout.CENTER);

        // BOTTOM BUTTON PANEL
        JPanel bottom = new JPanel();
        JButton showAll = new JButton("Show All");
        JButton showCat = new JButton("Show by Category");
        JButton totalBtn = new JButton("Total Spent");
        JButton maxBtn = new JButton("Max Expense");
        JButton monthlyBtn = new JButton("Monthly Report");
        JComboBox<String> searchField = new JComboBox<>(categories);
        searchField.setSelectedItem(null);
        searchField.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected,
                                                          boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);
                if (value == null && index == -1) {
                    lbl.setText("Select Category");
                    lbl.setForeground(Color.GRAY);
                } else {
                    lbl.setForeground(Color.BLACK);
                }
                return lbl;
            }
        });
        String[] months = {
                "January","February","March","April","May","June",
                "July","August","September","October","November","December"
        };
        JComboBox<String> monthSelect = new JComboBox<>(months);
        int currentYear = LocalDate.now().getYear();
        Integer[] years = new Integer[10];
        for(int i=0;i<10;i++) years[i] = currentYear - i;
        JComboBox<Integer> yearSelect = new JComboBox<>(years);

        bottom.add(showAll);
        bottom.add(new JLabel("Category:")); bottom.add(searchField);
        bottom.add(showCat);
        bottom.add(new JLabel("Month:")); bottom.add(monthSelect);
        bottom.add(new JLabel("Year:")); bottom.add(yearSelect);
        bottom.add(monthlyBtn); bottom.add(totalBtn); bottom.add(maxBtn);

        f.add(bottom, BorderLayout.SOUTH);

        // BUTTON ACTIONS
        addBtn.addActionListener(e -> {
            try {
                String cat = (String) categoryCombo.getSelectedItem();
                if (cat == null) { JOptionPane.showMessageDialog(f, "Please select a valid category!"); return; }
                double amt = Double.parseDouble(amountField.getText());
                String desc = descriptionField.getText();
                java.util.Date d = dateChooser.getDate();
                LocalDate ld = d.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
                manager.addExpense(cat, amt, desc, ld);

                categoryCombo.setSelectedItem(null); amountField.setText(""); descriptionField.setText(""); dateChooser.setDate(null);
                JOptionPane.showMessageDialog(f, "Expense Added!");
            } catch (Exception ex) { JOptionPane.showMessageDialog(f, "Invalid Input!"); }
        });

        showAll.addActionListener(e -> {
            table.setTableHeader(header); // Show header
            scroll.setColumnHeaderView(header);
            model.setRowCount(0);
            for (Expense ex : manager.allExpenses)
                model.addRow(new Object[]{ex.date, ex.category, "₹" + ex.amount, ex.description});
            scroll.revalidate();
            scroll.repaint();
        });

        showCat.addActionListener(e -> {
            table.setTableHeader(header); // Show header
            scroll.setColumnHeaderView(header);
            String c = (String) searchField.getSelectedItem();
            model.setRowCount(0);
            if (c != null) {
                for (Expense ex : manager.categoryMap.getOrDefault(c, new ArrayList<>()))
                    model.addRow(new Object[]{ex.date, ex.category, "₹" + ex.amount, ex.description});
            }
            scroll.revalidate();
            scroll.repaint();
        });

        totalBtn.addActionListener(e -> JOptionPane.showMessageDialog(f, "Total Spent = ₹" + manager.getTotal()));
        maxBtn.addActionListener(e -> {
            Expense max = manager.getMaxExpense();
            if (max != null) JOptionPane.showMessageDialog(f, "Max Expense:\n" + max);
        });

        monthlyBtn.addActionListener(e -> {
            table.setTableHeader(header); // Show header
            scroll.setColumnHeaderView(header);
            int month = monthSelect.getSelectedIndex() + 1;
            int year = (int) yearSelect.getSelectedItem();
            ArrayList<Expense> filtered = manager.getExpensesByMonth(month, year);
            model.setRowCount(0);
            double total = 0;
            for (Expense ex : filtered) {
                model.addRow(new Object[]{ex.date, ex.category, "₹" + ex.amount, ex.description});
                total += ex.amount;
            }
            scroll.revalidate();
            scroll.repaint();
            JOptionPane.showMessageDialog(f, "Total spent in " + months[month - 1] + " " + year + " = ₹" + total);
        });

        f.setVisible(true);
    }
}