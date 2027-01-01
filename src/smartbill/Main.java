package smartbill;
import javax.swing.*;
import java.nio.file.*;
public class Main {
    public static void main(String[] args){
        SwingUtilities.invokeLater(()->{
            BillStore store=new BillStore();Path file=Path.of("bills.tsv");
            if(Files.exists(file)){
                try{store.load(file);}catch(java.io.IOException e){JOptionPane.showMessageDialog(null,e.getMessage());}
            }else store.seed();
            BillView view=new BillView();new BillController(store,view,file);
            JFrame frame=new JFrame("Smart Bill - Electricity Bill Management");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);frame.setContentPane(view);frame.setSize(1250,720);
            frame.setLocationRelativeTo(null);frame.setVisible(true);
        });
    }
}
