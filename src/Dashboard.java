import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.math.BigDecimal;
import java.util.List;
class Dashboard extends JFrame {
    JPanel body=new JPanel(new BorderLayout());
    Dashboard(){
        super("CineManage | Aman.X.Cinematic");setDefaultCloseOperation(EXIT_ON_CLOSE);setSize(1200,800);setMinimumSize(new Dimension(900,630));setLocationRelativeTo(null);
        JPanel side=new JPanel();side.setBackground(Main.CARD);side.setPreferredSize(new Dimension(215,0));side.setLayout(new BoxLayout(side,BoxLayout.Y_AXIS));side.setBorder(BorderFactory.createEmptyBorder(22,15,22,15));
        side.add(Main.label("CINE / MANAGE",22));side.add(Main.label("CREATOR WORKSPACE",11));side.add(Box.createVerticalStrut(32));
        for(String item:new String[]{"Dashboard","Clients","Shoots","Projects","Payments","Invoices"}){
            JButton b=Main.button(item);b.setHorizontalAlignment(SwingConstants.LEFT);b.setMaximumSize(new Dimension(185,44));b.setAlignmentX(Component.LEFT_ALIGNMENT);b.addActionListener(e->showPage(item));side.add(b);side.add(Box.createVerticalStrut(10));
        }
        side.add(Box.createVerticalGlue());side.add(Main.label("AMAN.X.CINEMATIC",12));add(side,BorderLayout.WEST);add(body);showPage("Dashboard");
    }
    void showPage(String name){
        try{
            JPanel page=switch(name){case "Dashboard"->home();case "Invoices"->new InvoicePanel();default->new CrudPanel(name);};
            body.removeAll();body.add(page);body.revalidate();body.repaint();
        }catch(Exception e){Main.error(this,e);}
    }
    static String money(Object o){return "Rs. "+new BigDecimal(o.toString()).setScale(2,java.math.RoundingMode.HALF_UP).toPlainString();}
    JPanel home()throws SQLException{
        JPanel p=new JPanel(new BorderLayout(16,16));p.setBorder(BorderFactory.createEmptyBorder(25,25,25,25));
        JPanel head=new JPanel(new GridLayout(2,1));head.add(Main.label("Welcome, Aman!",32));head.add(Main.label("Your creative business at a glance",15));p.add(head,BorderLayout.NORTH);
        Object[] stats=DB.query("SELECT (SELECT COUNT(*) FROM clients), (SELECT COALESCE(SUM(amount),0) FROM payments), (SELECT COALESCE(SUM(GREATEST(p.total_amount-COALESCE(t.paid,0),0)),0) FROM projects p LEFT JOIN (SELECT project_id,SUM(amount) paid FROM payments GROUP BY project_id) t ON p.project_id=t.project_id), (SELECT COUNT(*) FROM projects WHERE status NOT IN ('Delivered','Cancelled'))").get(0);
        JPanel middle=new JPanel(new BorderLayout(15,15));JPanel cards=new JPanel(new GridLayout(2,2,12,12));
        String[] titles={"Total clients","Revenue received","Pending dues","Active projects"};
        for(int i=0;i<4;i++){JPanel c=new JPanel(new GridLayout(2,1));c.setBackground(Main.CARD);c.setBorder(BorderFactory.createEmptyBorder(12,18,12,18));c.add(Main.label(titles[i],15));JLabel v=Main.label(i==1||i==2?money(stats[i]):stats[i].toString(),27);v.setForeground(i==2?new Color(245,180,80):new Color(129,180,235));c.add(v);cards.add(c);}
        middle.add(cards,BorderLayout.NORTH);middle.add(new RevenueChart(DB.query("SELECT DATE_FORMAT(payment_date,'%Y-%m'), SUM(amount) FROM payments WHERE payment_date >= DATE_FORMAT(CURRENT_DATE - INTERVAL 5 MONTH,'%Y-%m-01') AND payment_date <= CURRENT_DATE GROUP BY 1 ORDER BY 1")),BorderLayout.CENTER);p.add(middle);
        JPanel upcoming=new JPanel(new BorderLayout());upcoming.setBackground(Main.CARD);upcoming.setBorder(BorderFactory.createEmptyBorder(12,15,12,15));upcoming.add(Main.label("Upcoming shoots",20),BorderLayout.NORTH);
        DefaultListModel<String> list=new DefaultListModel<>();for(Object[] r:DB.query("SELECT s.shoot_date,s.shoot_time,s.shoot_title,c.client_name FROM shoots s JOIN clients c ON c.client_id=s.client_id WHERE TIMESTAMP(s.shoot_date,s.shoot_time)>=NOW() AND s.status IN ('Scheduled','Confirmed') ORDER BY s.shoot_date,s.shoot_time LIMIT 6"))list.addElement(r[0]+"  "+r[1]+"   |   "+r[2]+"  -  "+r[3]);
        if(list.isEmpty())list.addElement("No upcoming shoots.");JList<String> l=new JList<>(list);l.setBackground(Main.CARD);l.setForeground(Main.INK);l.setVisibleRowCount(4);upcoming.add(new JScrollPane(l));p.add(upcoming,BorderLayout.SOUTH);return p;
    }
}
