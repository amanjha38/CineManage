import javax.swing.*;
import java.awt.*;
import java.sql.*;
public class Main {
    static final Color BG=new Color(17,19,25), CARD=new Color(29,33,43), INK=new Color(237,240,247), MUTED=new Color(158,170,190), ACCENT=new Color(105,112,210);
    public static void main(String[] args){
        SwingUtilities.invokeLater(()->{
            UIManager.put("Panel.background",BG); UIManager.put("Label.foreground",INK);
            UIManager.put("OptionPane.background",CARD); UIManager.put("OptionPane.messageForeground",INK);
            UIManager.put("TextField.background",CARD); UIManager.put("TextField.foreground",INK); UIManager.put("TextField.caretForeground",INK);
            UIManager.put("ComboBox.background",CARD); UIManager.put("ComboBox.foreground",INK);
            UIManager.put("Table.background",CARD); UIManager.put("Table.foreground",INK);
            UIManager.put("TableHeader.background",BG); UIManager.put("TableHeader.foreground",INK);
            try { DB.query("SELECT client_id FROM clients LIMIT 1"); new Dashboard().setVisible(true); }
            catch(SQLException e){error(null,e);}
        });
    }
    static JLabel label(String text,int size){JLabel l=new JLabel(text);l.setFont(new Font("Segoe UI",Font.PLAIN,size));l.setForeground(INK);return l;}
    static JButton button(String text){JButton b=new JButton(text);b.setBackground(ACCENT);b.setForeground(Color.WHITE);b.setFont(new Font("Segoe UI",Font.BOLD,14));b.setFocusPainted(false);b.setBorder(BorderFactory.createEmptyBorder(10,15,10,15));b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));return b;}
    static void error(Component c,Exception e){JOptionPane.showMessageDialog(c,e.getMessage(),"CineManage",JOptionPane.ERROR_MESSAGE);}
}
