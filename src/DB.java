import java.sql.*;
import java.util.*;
final class DB {
    static Connection open() throws SQLException {
        String password = System.getenv("CINEMANAGE_DB_PASSWORD");
        if (password == null || password.isBlank()) throw new SQLException("Run the PowerShell launcher and enter your database password.");
        return DriverManager.getConnection("jdbc:mysql://localhost:3306/cinemanage_db?connectTimeout=5000&socketTimeout=10000", "cinemanage_user", password);
    }
    static List<Object[]> query(String sql, Object... args) throws SQLException {
        try (Connection c=open(); PreparedStatement p=c.prepareStatement(sql)) {
            bind(p,args);
            try(ResultSet r=p.executeQuery()) {
                List<Object[]> rows=new ArrayList<>();
                int n=r.getMetaData().getColumnCount();
                while(r.next()){Object[] row=new Object[n]; for(int i=0;i<n;i++)row[i]=r.getObject(i+1); rows.add(row);}
                return rows;
            }
        }
    }
    static int change(String sql,Object... args) throws SQLException {
        try(Connection c=open(); PreparedStatement p=c.prepareStatement(sql)){bind(p,args);return p.executeUpdate();}
    }
    static void bind(PreparedStatement p,Object[] args)throws SQLException {
        for(int i=0;i<args.length;i++)p.setObject(i+1,args[i]);
    }
}
