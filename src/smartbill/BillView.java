package smartbill;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public final class BillView extends JPanel {
    public final CardLayout pages = new CardLayout();
    public final JPanel cards = new JPanel(pages);
    public final JTextField loginUser = new JTextField(16);
    public final JPasswordField password = new JPasswordField(16);
    public final JButton login = new JButton("Sign in");
    public final JLabel loginMessage = new JLabel("Demo account: admin / smartbill");
    public final JLabel count = new JLabel(), total = new JLabel(), unpaid = new JLabel(),
            weekly = new JLabel(), monthly = new JLabel(), recent = new JLabel();
    public final JTextField id = new JTextField(), customer = new JTextField(), date = new JTextField(),
        previous = new JTextField(), current = new JTextField(), rate = new JTextField("10.00"), query = new JTextField(18);
    public final JCheckBox paid = new JCheckBox("Paid");
    public final JButton create = new JButton("Add"), update = new JButton("Update"),
        delete = new JButton("Delete"), clear = new JButton("Clear"),
        search = new JButton("Search ID"), partial = new JButton("Partial search"), all = new JButton("Show all"),
        sort = new JButton("Sort"), save = new JButton("Save"), load = new JButton("Reload");
    public final JComboBox<String> order = new JComboBox<>(new String[]{"Amount ascending","Amount descending","Date ascending","Date descending"});
    public final JLabel status = new JLabel("Ready");
    public final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID","Customer","Date","Units","Amount (NPR)","Status"},0) {
        public boolean isCellEditable(int row, int col) { return false; }
    };
    public final JTable table = new JTable(tableModel);
    public final JButton home = new JButton("Home"), records = new JButton("Bills"), logout = new JButton("Sign out");
    private static final Color NAVY = new Color(25,46,65);
    public BillView() {
        super(new BorderLayout()); setBackground(Color.WHITE);
        JPanel loginPanel=new JPanel(new GridBagLayout()); loginPanel.setBackground(new Color(236,242,246));
        JPanel box=new JPanel(new GridLayout(0,1,0,12)); box.setBorder(BorderFactory.createEmptyBorder(28,40,28,40));
        JLabel title=new JLabel("Smart Bill"); title.setFont(new Font("SansSerif",Font.BOLD,28));
        box.add(title); box.add(new JLabel("Electricity bill management")); box.add(new JLabel("Username"));
        box.add(loginUser); box.add(new JLabel("Password")); box.add(password); box.add(login); box.add(loginMessage);
        loginPanel.add(box); cards.add(loginPanel,"login");
        JPanel dashboard=new JPanel(new BorderLayout(10,10)); dashboard.setBorder(BorderFactory.createEmptyBorder(18,22,18,22));
        JPanel bar=new JPanel(new FlowLayout(FlowLayout.LEFT,14,8)); bar.setBackground(NAVY);
        JLabel brand=new JLabel("SMART BILL");brand.setForeground(Color.WHITE);brand.setFont(new Font("SansSerif",Font.BOLD,19));
        bar.add(brand); JLabel welcome=new JLabel("Welcome, administrator");welcome.setForeground(Color.WHITE);bar.add(welcome);bar.add(home); bar.add(records); bar.add(save); bar.add(load); bar.add(logout);
        dashboard.add(bar,BorderLayout.NORTH);
        JPanel center=new JPanel(new BorderLayout(8,8));
        JPanel summary=new JPanel(new GridLayout(2,3,12,10));
        for(JLabel label:new JLabel[]{count,total,unpaid,weekly,monthly,recent}) {
            label.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(195,207,216)),BorderFactory.createEmptyBorder(12,12,12,12)));
            label.setOpaque(true);label.setBackground(Color.WHITE);summary.add(label);
        }
        center.add(summary,BorderLayout.NORTH);
        JPanel body=new JPanel(new BorderLayout(8,8));
        JPanel controls=new JPanel(new FlowLayout(FlowLayout.LEFT)); controls.add(query);controls.add(search);controls.add(partial);controls.add(all);controls.add(order);controls.add(sort);
        body.add(controls,BorderLayout.NORTH); table.setRowHeight(26);table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        body.add(new JScrollPane(table),BorderLayout.CENTER);
        JPanel form=new JPanel(new GridLayout(0,2,8,7)); form.setBorder(BorderFactory.createTitledBorder("Bill details"));
        String[] labels={"Bill ID","Customer","Date (YYYY-MM-DD)","Previous reading","Current reading","Rate (NPR/unit)","Payment"};
        JComponent[] fields={id,customer,date,previous,current,rate,paid};
        for(int i=0;i<labels.length;i++){form.add(new JLabel(labels[i]));form.add(fields[i]);}
        form.add(create);form.add(update);form.add(delete);form.add(clear); body.add(form,BorderLayout.EAST);
        center.add(body,BorderLayout.CENTER);dashboard.add(center,BorderLayout.CENTER);dashboard.add(status,BorderLayout.SOUTH);
        cards.add(dashboard,"dashboard"); add(cards,BorderLayout.CENTER); pages.show(cards,"login");
    }
    public void display(Bill[] bills) {
        tableModel.setRowCount(0);
        for(Bill b:bills) tableModel.addRow(new Object[]{b.id,b.customer,b.date,b.units(),b.amount(),b.paid?"Paid":"Unpaid"});
    }
    public void fill(Bill b) {
        id.setText(b.id);customer.setText(b.customer);date.setText(b.date.toString());
        previous.setText(""+b.previous);current.setText(""+b.current);rate.setText(b.rate.toPlainString());paid.setSelected(b.paid);
    }
    public void reset() {
        id.setText("");customer.setText("");date.setText(java.time.LocalDate.now().toString());
        previous.setText("");current.setText("");rate.setText("10.00");paid.setSelected(false);table.clearSelection();
    }
}
