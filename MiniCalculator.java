import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.regex.Pattern;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class MiniCalculator extends JFrame {

    private static final Font FONT = new Font("Dialog", Font.PLAIN, 14);
    private static final Pattern NUMBER = Pattern.compile("[-+]?(\\d+(\\.\\d*)?|\\.\\d+)");

    private final JTextField firstField = new JTextField(10);
    private final JTextField secondField = new JTextField(10);
    private final JTextField resultField = new JTextField(10);

    public MiniCalculator() {
        super("Mini Calculator");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridLayout(4, 1, 5, 5));

        JLabel firstLabel = new JLabel("Enter First Number:");
        JLabel secondLabel = new JLabel("Enter Second Number:");
        JLabel resultLabel = new JLabel("Result:");

        add(makeRow(firstLabel, firstField));
        add(makeRow(secondLabel, secondField));

        JPanel buttonRow = new JPanel(new FlowLayout());
        for (String op : new String[] {"+", "-", "x", "/", "Rem"}) {
            JButton button = new JButton(op);
            styleControl(button);
            button.addActionListener(e -> calculate(op));
            buttonRow.add(button);
        }
        add(buttonRow);

        add(makeRow(resultLabel, resultField));

        // Design properties at startup
        styleControl(firstLabel);
        styleControl(secondLabel);
        styleControl(resultLabel);
        styleControl(firstField);
        styleControl(secondField);
        styleControl(resultField);
        firstField.setText("");
        firstField.setEditable(true);
        secondField.setText("");
        secondField.setEditable(true);
        resultField.setEditable(false);
        resultField.setForeground(Color.BLUE);

        pack();
        setLocationRelativeTo(null);
    }

    private JPanel makeRow(JLabel label, JTextField field) {
        JPanel row = new JPanel(new FlowLayout());
        row.add(label);
        row.add(field);
        return row;
    }

    private void styleControl(javax.swing.JComponent c) {
        c.setFont(FONT);
        c.setForeground(Color.BLACK);
        c.setEnabled(true);
    }

    private void calculate(String op) {
        String firstText = firstField.getText().trim();
        String secondText = secondField.getText().trim();

        
        if (firstText.isEmpty()) {
            showError("The first number cannot be blank");
            return;
        }
        if (secondText.isEmpty()) {
            showError("The second number cannot be blank");
            return;
        }
        if (!NUMBER.matcher(firstText).matches()) {
            showError("The first number must have only digits");
            return;
        }
        if (!NUMBER.matcher(secondText).matches()) {
            showError("The second number must have only digits");
            return;
        }

        double first = Double.parseDouble(firstText);
        double second = Double.parseDouble(secondText);

        if ((op.equals("/") || op.equals("Rem")) && second == 0) {
            showError("Cannot divide by zero, change the second number");
            return;
        }

        double result;
        switch (op) {
            case "+": result = first + second; break;
            case "-": result = first - second; break;
            case "x": result = first * second; break;
            case "/": result = first / second; break;
            default:  result = first % second; break;
        }
        resultField.setText(format(result));
    }

    
    private String format(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            return String.valueOf(value);
        }
        BigDecimal rounded = BigDecimal.valueOf(value).setScale(10, RoundingMode.HALF_UP);
        return rounded.stripTrailingZeros().toPlainString();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MiniCalculator().setVisible(true));
    }
}