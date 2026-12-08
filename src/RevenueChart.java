import javax.swing.*;
import java.awt.*;
import java.time.YearMonth;
import java.util.*;
class RevenueChart extends JPanel {
    final String[] labels=new String[6];final double[] amounts=new double[6];
    RevenueChart(java.util.List<Object[]> rows){
        setPreferredSize(new Dimension(500,180));setBackground(Main.CARD);
        for(int i=0;i<6;i++){labels[i]=YearMonth.now().minusMonths(5-i).toString();for(Object[] r:rows)if(labels[i].equals(r[0]))amounts[i]=((Number)r[1]).doubleValue();}
    }
    protected void paintComponent(Graphics g){super.paintComponent(g);Graphics2D a=(Graphics2D)g.create();a.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);a.setColor(Main.INK);a.setFont(new Font("Segoe UI",Font.BOLD,16));a.drawString("Revenue received | last six months",16,24);double max=Math.max(1,Arrays.stream(amounts).max().orElse(0));int base=getHeight()-28, h=Math.max(1,base-62), step=(getWidth()-36)/6;
    a.setFont(new Font("Segoe UI",Font.PLAIN,11));for(int i=0;i<6;i++){int x=18+i*step,bar=(int)(h*amounts[i]/max);a.setColor(Main.ACCENT);a.fillRoundRect(x+step/5,base-bar,step*3/5,bar,8,8);a.setColor(Main.INK);a.drawString(String.format("Rs. %.0f",amounts[i]),x,base-bar-5);a.drawString(labels[i],x,base+16);}a.dispose();}
}
