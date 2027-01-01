package smartbill;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.nio.file.*;
import java.util.Comparator;
import javax.swing.SwingUtilities;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

public class SmartBillTest {
    private static int passed;
    private static void check(String id,boolean condition){if(!condition)throw new AssertionError(id);System.out.println(id+" PASS");passed++;}
    private static void reject(String id,Runnable action){try{action.run();throw new AssertionError(id);}catch(IllegalArgumentException e){check(id,true);}}
    private static Bill example(String id,int previous,int current){return new Bill(id,"Test customer",LocalDate.now(),previous,current,new BigDecimal("10.00"),false);}
    private static void layout(Container c){c.doLayout();for(Component component:c.getComponents())if(component instanceof Container nested)layout(nested);}
    private static void capture(BillView view,Path file)throws Exception{
        view.setSize(1250,720);layout(view);
        BufferedImage image=new BufferedImage(1250,720,BufferedImage.TYPE_INT_RGB);
        Graphics2D g=image.createGraphics();view.printAll(g);g.dispose();ImageIO.write(image,"png",file.toFile());
    }
    public static void main(String[] args)throws Exception{
        BillStore s=new BillStore();s.seed();
        check("T01",s.size()==5);check("T02",s.total(false).compareTo(new BigDecimal("8000"))==0);
        s.add(example("B006",10,20));check("T03",s.size()==6 && s.find("B006").units()==10);
        reject("T04",()->s.add(example("b006",0,10)));
        s.update("B006",example("B006",10,30));check("T05",s.find("B006").units()==20);
        s.delete("B006");check("T06",s.size()==5 && s.find("B006")==null);
        reject("T07",()->example("B007",20,10));
        reject("T08",()->new Bill("B007"," ",LocalDate.now(),0,10,BigDecimal.ONE,false));
        reject("T09",()->new Bill("B007","Test",LocalDate.now().plusDays(1),0,10,BigDecimal.ONE,false));
        reject("T10",()->new Bill("B007","Test",LocalDate.now(),0,10,BigDecimal.ZERO,false));
        check("T11",s.binarySearch("b003").id.equals("B003")&&s.binarySearch("NOPE")==null);
        check("T12",s.linearSearch("thapa").length==1);
        Bill[] a=BillStore.sort(s.all(),Comparator.comparing(Bill::amount).reversed());
        check("T13",a[0].amount().compareTo(a[4].amount())>=0);
        Path file=Files.createTempFile("smartbill-test",".tsv");s.save(file);
        BillStore loaded=new BillStore();loaded.load(file);check("T14",loaded.size()==5&&loaded.total(false).equals(s.total(false)));
        Files.writeString(file,"invalid");try{loaded.load(file);throw new AssertionError("T15");}catch(java.io.IOException e){check("T15",loaded.size()==5);}
        Files.delete(file);
        Path evidence=args.length>0?Path.of(args[0]):null;
        SwingUtilities.invokeAndWait(()->{
            try{
                BillStore uiStore=new BillStore();uiStore.seed();BillView v=new BillView();new BillController(uiStore,v,Path.of("test-bills.tsv"));
                if(evidence!=null)capture(v,evidence.resolve("login.png"));
                v.loginUser.setText("admin");v.password.setText("wrong");v.login.doClick();check("T16",v.loginMessage.getText().contains("Invalid"));
                v.password.setText("smartbill");v.login.doClick();check("T17",v.tableModel.getRowCount()==5);
                if(evidence!=null)capture(v,evidence.resolve("dashboard.png"));
                v.id.setText("B099");v.customer.setText("Test");v.previous.setText("abc");v.current.setText("10");v.create.doClick();
                check("T18",v.status.getText().contains("valid numbers"));
                if(evidence!=null)capture(v,evidence.resolve("validation.png"));
                v.clear.doClick();v.query.setText("B003");v.search.doClick();check("T19",v.tableModel.getRowCount()==1);
                if(evidence!=null)capture(v,evidence.resolve("search.png"));
            }catch(Exception e){throw new RuntimeException(e);}
        });
        System.out.println("Total: "+passed+" tests passed.");
    }
}
