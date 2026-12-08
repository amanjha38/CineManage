import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.*;
class InvoicePanel extends JPanel {
    final JComboBox<CrudPanel.Option> projects=new JComboBox<>();
    final DefaultTableModel model=new DefaultTableModel(new String[]{"Invoice","Project","Issued","Bill to","Description","Total","Paid"},0){public boolean isCellEditable(int r,int c){return false;}};
    final JTable table=new JTable(model);
    InvoicePanel()throws SQLException{
        setLayout(new BorderLayout(12,12));setBorder(BorderFactory.createEmptyBorder(24,24,24,24));
        JPanel top=new JPanel(new BorderLayout(8,12));top.add(Main.label("Invoices",30),BorderLayout.NORTH);
        for(Object[] r:DB.query("SELECT project_id,title FROM projects ORDER BY title"))projects.addItem(new CrudPanel.Option(((Number)r[0]).intValue(),r[1]+" (#"+r[0]+")"));
        JPanel controls=new JPanel(new FlowLayout(FlowLayout.LEFT));controls.add(Main.label("Project",14));controls.add(projects);
        JButton create=Main.button("Generate invoice"), export=Main.button("Save PDF"), print=Main.button("Print");controls.add(create);controls.add(export);controls.add(print);top.add(controls);add(top,BorderLayout.NORTH);
        table.setRowHeight(32);table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);add(new JScrollPane(table));add(Main.label("Invoices preserve the fee and received amount at the time of generation.",13),BorderLayout.SOUTH);
        create.addActionListener(e->perform(()->generate()));export.addActionListener(e->perform(()->save()));print.addActionListener(e->perform(()->preview().print()));load();
    }
    interface Task{void run()throws Exception;}
    void perform(Task t){try{t.run();}catch(Exception e){Main.error(this,e);}}
    void load()throws SQLException{var rows=DB.query("SELECT invoice_id,project_id,issued_date,bill_to,description,total,paid FROM invoices ORDER BY invoice_id DESC");model.setRowCount(0);for(Object[] r:rows)model.addRow(r);}
    void generate()throws SQLException{
        CrudPanel.Option p=(CrudPanel.Option)projects.getSelectedItem();if(p==null)throw new IllegalArgumentException("Create a project first.");
        DB.change("INSERT INTO invoices (project_id,issued_date,bill_to,description,total,paid) SELECT p.project_id,CURRENT_DATE,LEFT(CONCAT(c.client_name,IF(COALESCE(c.business_name,'')='', '', CONCAT(' / ',c.business_name))),255),p.title,p.total_amount,COALESCE((SELECT SUM(amount) FROM payments WHERE project_id=p.project_id),0) FROM projects p JOIN clients c ON c.client_id=p.client_id WHERE p.project_id=?",p.id());load();if(model.getRowCount()>0)table.setRowSelectionInterval(0,0);
    }
    String invoice(){int r=table.getSelectedRow();if(r<0)throw new IllegalArgumentException("Select an invoice first.");Object[] v=new Object[7];for(int i=0;i<7;i++)v[i]=model.getValueAt(r,i);BigDecimal due=new BigDecimal(v[5].toString()).subtract(new BigDecimal(v[6].toString()));
        return "AMAN.X.CINEMATIC\nCINE MANAGE | INVOICE\n\nInvoice #"+v[0]+"\nIssued: "+v[2]+"\nBill to: "+v[3]+"\n\nService: "+v[4]+"\n\nTotal: "+Dashboard.money(v[5])+"\nReceived: "+Dashboard.money(v[6])+"\n"+(due.signum()<0?"Credit: "+Dashboard.money(due.negate()):"Balance due: "+Dashboard.money(due))+"\n\nThank you for your business!\n";
    }
    JTextArea preview(){JTextArea a=new JTextArea(invoice());a.setFont(new Font("Monospaced",Font.PLAIN,14));a.setLineWrap(true);a.setWrapStyleWord(true);return a;}
    void save()throws IOException{String content=invoice();JFileChooser chooser=new JFileChooser();chooser.setSelectedFile(new File("CineManage-invoice-"+model.getValueAt(table.getSelectedRow(),0)+".pdf"));if(chooser.showSaveDialog(this)!=JFileChooser.APPROVE_OPTION)return;Path path=chooser.getSelectedFile().toPath();if(!path.toString().toLowerCase(Locale.ROOT).endsWith(".pdf"))path=Path.of(path+".pdf");if(Files.exists(path)&&JOptionPane.showConfirmDialog(this,"Replace existing PDF?","Confirm",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;SimplePdf.write(path,content);JOptionPane.showMessageDialog(this,"Invoice saved: "+path);}
}
