import javax.swing.*;
import javax.swing.table.*;
import javax.swing.event.*;
import java.awt.*;
import java.sql.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;
import java.util.regex.Pattern;

class CrudPanel extends JPanel {
    record Field(String column,String label,String type,int max,String[] choices){}
    record Spec(String table,String id,Field[] fields){}
    record Option(int id,String label){public String toString(){return label;}}
    static Field f(String c,String l,String t,int max,String... choices){return new Field(c,l,t,max,choices);}
    static Spec spec(String name){return switch(name){
        case "Clients" -> new Spec("clients","client_id",new Field[]{f("client_name","Client name","required",100),f("business_name","Business","text",150),f("phone","Phone","text",20),f("email","Email","text",150)});
        case "Shoots" -> new Spec("shoots","shoot_id",new Field[]{f("client_id","Client","client",0),f("shoot_title","Shoot title","required",150),f("shoot_date","Date (YYYY-MM-DD)","date",0),f("shoot_time","Time (HH:mm)","time",0),f("location","Location","text",255),f("shoot_type","Shoot type","text",100),f("status","Status","choice",0,"Scheduled","Confirmed","Completed","Cancelled"),f("notes","Notes","text",2000)});
        case "Projects" -> new Spec("projects","project_id",new Field[]{f("client_id","Client","client",0),f("title","Project title","required",150),f("deadline","Deadline (YYYY-MM-DD)","date",0),f("status","Status","choice",0,"Planned","Editing","Review","Delivered","Cancelled"),f("total_amount","Agreed fee (INR)","money",0),f("notes","Notes","text",2000)});
        case "Payments" -> new Spec("payments","payment_id",new Field[]{f("project_id","Project","project",0),f("amount","Amount received (INR)","positive",0),f("payment_date","Date (YYYY-MM-DD)","date",0),f("method","Method","choice",0,"UPI","Cash","Bank transfer","Other"),f("notes","Notes","text",2000)});
        default -> throw new IllegalArgumentException(name);};}
    final Spec spec; final JComponent[] inputs; final DefaultTableModel model; final JTable table; final TableRowSorter<DefaultTableModel> sorter;
    final JLabel balance=Main.label("",13); final JTextField search=new JTextField(); final Map<Integer,String> names=new HashMap<>();
    CrudPanel(String name)throws SQLException{
        spec=spec(name);inputs=new JComponent[spec.fields.length];
        setLayout(new BorderLayout(12,12));setBorder(BorderFactory.createEmptyBorder(22,24,22,24));
        JPanel top=new JPanel(new BorderLayout(10,12));top.add(Main.label(name+" management",30),BorderLayout.NORTH);
        JPanel form=new JPanel(new GridLayout(0,4,8,8));form.setBorder(BorderFactory.createEmptyBorder(8,0,8,0));
        for(int i=0;i<spec.fields.length;i++){Field f=spec.fields[i];form.add(Main.label(f.label,13));
            if(f.type.equals("client")||f.type.equals("project")){
                JComboBox<Option> c=new JComboBox<>();String sql=f.type.equals("client")?"SELECT client_id, CONCAT(client_name,' (#',client_id,')') FROM clients ORDER BY client_name":"SELECT project_id, CONCAT(title,' (#',project_id,')') FROM projects ORDER BY title";
                for(Object[] r:DB.query(sql)){int id=((Number)r[0]).intValue();String label=r[1].toString();names.put(id,label);c.addItem(new Option(id,label));}inputs[i]=c;
            }else if(f.type.equals("choice"))inputs[i]=new JComboBox<>(f.choices);
            else {JTextField t=new JTextField();t.setPreferredSize(new Dimension(115,32));inputs[i]=t;}
            form.add(inputs[i]);
        }
        top.add(form,BorderLayout.CENTER);JPanel controls=new JPanel(new FlowLayout(FlowLayout.LEFT));
        for(String action:new String[]{"Add","Update","Delete","Clear","Refresh"}){JButton b=Main.button(action);b.addActionListener(e->act(action));controls.add(b);}
        top.add(controls,BorderLayout.SOUTH);add(top,BorderLayout.NORTH);
        String[] columns=new String[spec.fields.length+1];columns[0]="ID";for(int i=0;i<spec.fields.length;i++)columns[i+1]=spec.fields[i].label;
        model=new DefaultTableModel(columns,0){public boolean isCellEditable(int r,int c){return false;}};
        table=new JTable(model);table.setRowHeight(30);table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        for(int i=0;i<columns.length;i++)table.getColumnModel().getColumn(i).setPreferredWidth(i==0?55:150);
        sorter=new TableRowSorter<>(model);table.setRowSorter(sorter);
        JPanel center=new JPanel(new BorderLayout(8,8));JPanel find=new JPanel(new BorderLayout(8,8));find.add(Main.label("Search",14),BorderLayout.WEST);find.add(search);center.add(find,BorderLayout.NORTH);center.add(new JScrollPane(table));add(center);if(name.equals("Payments")||name.equals("Projects"))add(balance,BorderLayout.SOUTH);
        search.getDocument().addDocumentListener(new DocumentListener(){public void insertUpdate(DocumentEvent e){filter();}public void removeUpdate(DocumentEvent e){filter();}public void changedUpdate(DocumentEvent e){filter();}});
        table.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting())select();});clear();load();
    }
    void filter(){sorter.setRowFilter(RowFilter.regexFilter("(?i)"+Pattern.quote(search.getText())));}
    String columns(){return String.join(",",Arrays.stream(spec.fields).map(Field::column).toList());}
    void load()throws SQLException{
        var rows=DB.query("SELECT "+spec.id+","+columns()+" FROM "+spec.table+" ORDER BY "+spec.id+" DESC");
        model.setRowCount(0);for(Object[] r:rows){for(int i=0;i<spec.fields.length;i++)if(spec.fields[i].type.equals("client")||spec.fields[i].type.equals("project")){int id=((Number)r[i+1]).intValue();r[i+1]=new Option(id,names.getOrDefault(id,"#"+id));}model.addRow(r);}
        if(spec.table.equals("payments")||spec.table.equals("projects")){Object[] totals=DB.query("SELECT COALESCE(SUM(total_amount),0), (SELECT COALESCE(SUM(amount),0) FROM payments), COALESCE(SUM(GREATEST(total_amount-COALESCE(t.paid,0),0)),0) FROM projects p LEFT JOIN (SELECT project_id,SUM(amount) paid FROM payments GROUP BY project_id) t ON p.project_id=t.project_id").get(0);balance.setText("Agreed: "+Dashboard.money(totals[0])+"  |  Received: "+Dashboard.money(totals[1])+"  |  Pending: "+Dashboard.money(totals[2]));}
    }
    int selected(){int r=table.getSelectedRow();if(r<0)throw new IllegalArgumentException("Select a record first.");return table.convertRowIndexToModel(r);}
    void select(){if(table.getSelectedRow()<0)return;int r=selected();for(int i=0;i<inputs.length;i++){Object v=model.getValueAt(r,i+1);if(inputs[i] instanceof JTextField t)t.setText(v==null?"":v.toString());else if(inputs[i] instanceof JComboBox<?> c){if(v instanceof Option o){for(int j=0;j<c.getItemCount();j++)if(c.getItemAt(j) instanceof Option x && x.id==o.id)c.setSelectedIndex(j);}else c.setSelectedItem(v);}}}
    void clear(){table.clearSelection();for(int i=0;i<inputs.length;i++){if(inputs[i] instanceof JTextField t)t.setText(switch(spec.fields[i].type){case "date"->LocalDate.now().toString();case "time"->"10:00";default->"";});else if(inputs[i] instanceof JComboBox<?> c && c.getItemCount()>0)c.setSelectedIndex(0);}}
    Object[] values(){Object[] a=new Object[inputs.length];for(int i=0;i<a.length;i++){Field f=spec.fields[i];if(inputs[i] instanceof JComboBox<?> c){Object o=c.getSelectedItem();if(o==null)throw new IllegalArgumentException("Create a "+f.label+" first.");a[i]=o instanceof Option x?x.id:o;continue;}
        String s=((JTextField)inputs[i]).getText().trim();if(f.max>0&&s.length()>f.max)throw new IllegalArgumentException(f.label+" is too long.");
        try{a[i]=switch(f.type){case "required"->{if(s.isEmpty())throw new IllegalArgumentException();yield s;}case "date"->java.sql.Date.valueOf(LocalDate.parse(s));case "time"->Time.valueOf(LocalTime.parse(s));case "money","positive"->{BigDecimal m=new BigDecimal(s);if(m.scale()>2||m.compareTo(new BigDecimal("9999999999.99"))>0||m.signum()<0||(f.type.equals("positive")&&m.signum()==0))throw new IllegalArgumentException();yield m;}default->s;};}catch(RuntimeException e){throw new IllegalArgumentException("Invalid "+f.label+". Check the format and value.");}}
        return a;}
    void act(String action){try{
        switch(action){
            case "Clear"->{clear();return;}
            case "Refresh"->{load();clear();return;}
            case "Add"->{Object[] a=values();DB.change("INSERT INTO "+spec.table+" ("+columns()+") VALUES ("+String.join(",",Collections.nCopies(a.length,"?"))+")",a);}
            case "Update"->{int id=((Number)model.getValueAt(selected(),0)).intValue();Object[] a=Arrays.copyOf(values(),inputs.length+1);a[inputs.length]=id;DB.change("UPDATE "+spec.table+" SET "+String.join(",",Arrays.stream(spec.fields).map(f->f.column+"=?").toList())+" WHERE "+spec.id+"=?",a);}
            case "Delete"->{int id=((Number)model.getValueAt(selected(),0)).intValue();if(JOptionPane.showConfirmDialog(this,"Delete selected record? Linked records may prevent deletion.","Confirm",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;DB.change("DELETE FROM "+spec.table+" WHERE "+spec.id+"=?",id);}
        }load();clear();
    }catch(Exception e){Main.error(this,e);}}
}
