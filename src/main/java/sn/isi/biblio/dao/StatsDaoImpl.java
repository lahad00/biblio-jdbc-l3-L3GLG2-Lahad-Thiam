package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import java.sql.*;
import java.math.BigDecimal;
import java.util.*;

public class StatsDaoImpl {
    private List<String> rows(String sql, Integer limit) {
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement(sql)){
            if(limit!=null)p.setInt(1,limit);try(ResultSet r=p.executeQuery()){
                List<String> out=new ArrayList<>();while(r.next())out.add(r.getString("label")+" | "+r.getLong("total"));return out;
            }
        }catch(SQLException e){throw new IllegalStateException("Statistique impossible : "+e.getMessage(),e);}
    }
    public List<String> topBorrowedBooks(int limit){return rows("SELECT b.title AS label,COUNT(l.id) AS total FROM book b JOIN loan l ON l.book_id=b.id GROUP BY b.id,b.title ORDER BY total DESC,b.title LIMIT ?",limit);}
    public List<String> loansByCategory(){return rows("SELECT c.label AS label,COUNT(l.id) AS total FROM category c LEFT JOIN book b ON b.category_id=c.id LEFT JOIN loan l ON l.book_id=b.id GROUP BY c.id,c.label ORDER BY total DESC,c.label",null);}
    public List<String> topStudents(int limit){return rows("SELECT s.first_name || ' ' || s.last_name AS label,COUNT(l.id) AS total FROM student s JOIN loan l ON l.student_id=s.id GROUP BY s.id,s.first_name,s.last_name ORDER BY total DESC,s.last_name LIMIT ?",limit);}
    public BigDecimal occupancyRate(){
        String sql="SELECT COALESCE(100.0*SUM(total_copies-available_copies)/NULLIF(SUM(total_copies),0),0) AS rate FROM book";
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement(sql);ResultSet r=p.executeQuery()){r.next();return r.getBigDecimal("rate");}
        catch(SQLException e){throw new IllegalStateException("Taux d'occupation impossible : "+e.getMessage(),e);}
    }
}
