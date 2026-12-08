import java.nio.file.*;
import java.awt.image.BufferedImage;
import java.time.YearMonth;
import java.math.BigDecimal;
import java.util.List;
public class SmokeTest {
    public static void main(String[] args)throws Exception {
        for(String s:new String[]{"Clients","Shoots","Projects","Payments"})
            if(CrudPanel.spec(s).fields().length==0) throw new AssertionError(s);
        if(!Dashboard.money(new BigDecimal("12.5")).equals("Rs. 12.50"))throw new AssertionError("Money formatting");
        RevenueChart c=new RevenueChart(List.<Object[]>of(new Object[]{YearMonth.now().toString(),new BigDecimal("500")}));
        if(c.amounts[5]!=500)throw new AssertionError("Chart data");
        c.setSize(600,240);c.paint(new BufferedImage(600,240,BufferedImage.TYPE_INT_RGB).getGraphics());
        Path p=Files.createTempFile("cinemanage-test-", ".pdf");
        SimplePdf.write(p,"Invoice #1\nClient (test)\nTotal: Rs. 500.00");
        if(!Files.readString(p).startsWith("%PDF-1.4"))throw new AssertionError("PDF");
        Files.delete(p);System.out.println("All smoke tests passed.");
    }
}
