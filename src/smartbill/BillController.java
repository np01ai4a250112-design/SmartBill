package smartbill;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.nio.file.Path;
import java.io.IOException;
import javax.swing.JOptionPane;

public final class BillController {
    private final BillStore model;
    private final BillView view;
    private final Path file;
    private String selected;
    public BillController(BillStore model, BillView view, Path file) {
        this.model=model;this.view=view;this.file=file;
        view.login.addActionListener(e->{
            if (view.loginUser.getText().equals("admin") && java.util.Arrays.equals(view.password.getPassword(),"smartbill".toCharArray())){
                view.password.setText("");view.pages.show(view.cards,"dashboard");refresh();view.reset();
            } else view.loginMessage.setText("Invalid username or password.");
        });
        view.logout.addActionListener(e->{view.loginUser.setText("");view.password.setText("");view.pages.show(view.cards,"login");});
        view.home.addActionListener(e->refresh());view.records.addActionListener(e->refresh());
        view.create.addActionListener(e->run(()->{model.add(read());refresh();reset();message("Bill added.");}));
        view.update.addActionListener(e->run(()->{model.update(selected,read());refresh();reset();message("Bill updated.");}));
        view.delete.addActionListener(e->run(()->{
            if(selected==null) throw new IllegalArgumentException("Select a bill first.");
            if(JOptionPane.showConfirmDialog(view,"Delete "+selected+"?","Delete",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){
                model.delete(selected);refresh();reset();message("Bill deleted.");
            }
        }));
        view.clear.addActionListener(e->reset());view.all.addActionListener(e->refresh());
        view.search.addActionListener(e->run(()->{
            Bill b=model.binarySearch(view.query.getText());
            view.display(b==null?new Bill[0]:new Bill[]{b});message(b==null?"No matching ID.":"Bill found.");
        }));
        view.partial.addActionListener(e->run(()->{
            Bill[] result=model.linearSearch(view.query.getText());view.display(result);message(result.length+" matching record(s).");
        }));
        view.sort.addActionListener(e->{
            int i=view.order.getSelectedIndex();
            Comparator<Bill> cmp=i<2?Comparator.comparing(Bill::amount):Comparator.comparing(b->b.date);
            if(i%2==1)cmp=cmp.reversed();view.display(BillStore.sort(model.all(),cmp));message("Records sorted.");
        });
        view.save.addActionListener(e->run(()->{model.save(file);message("Records saved.");}));
        view.load.addActionListener(e->run(()->{
            if(JOptionPane.showConfirmDialog(view,"Reload saved records? Unsaved changes will be lost.","Reload",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){
                model.load(file);refresh();reset();message("Records reloaded.");
            }
        }));
        view.table.getSelectionModel().addListSelectionListener(e->{
            if(!e.getValueIsAdjusting()&&view.table.getSelectedRow()>=0){
                selected=view.tableModel.getValueAt(view.table.getSelectedRow(),0).toString();
                Bill b=model.find(selected);if(b!=null)view.fill(b);
            }
        });
        refresh();
    }
    private Bill read() {
        return new Bill(view.id.getText().trim(),view.customer.getText(),LocalDate.parse(view.date.getText().trim()),
            Integer.parseInt(view.previous.getText().trim()),Integer.parseInt(view.current.getText().trim()),
            new BigDecimal(view.rate.getText().trim()),view.paid.isSelected());
    }
    private void reset(){selected=null;view.reset();}
    private void message(String text){view.status.setText(text);}
    private interface Action {void execute() throws IOException;}
    private void run(Action a){
        try{a.execute();}
        catch(NumberFormatException e){message("Enter valid numbers for readings and rate.");}
        catch(DateTimeParseException e){message("Enter a valid date in YYYY-MM-DD format.");}
        catch(IllegalArgumentException e){message(e.getMessage());}
        catch(IOException e){message("File error: "+e.getMessage());}
    }
    public void refresh(){
        LocalDate today=LocalDate.now();
        view.count.setText("Bills: "+model.size());view.total.setText("Total NPR "+model.total(false));
        view.unpaid.setText("Unpaid NPR "+model.total(true));view.weekly.setText("Last 7 days NPR "+model.periodTotal(today.minusDays(6),today));
        view.monthly.setText("This month NPR "+model.periodTotal(today.withDayOfMonth(1),today));
        view.recent.setText("Recent: "+model.recentText());view.display(model.all());selected=null;
    }
}
