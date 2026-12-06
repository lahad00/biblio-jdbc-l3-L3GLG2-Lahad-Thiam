package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import java.sql.*;
import java.util.*;

/** JDBC access for the console modules. All user values are passed as SQL parameters. */
public class LibraryDaoImpl implements LibraryDao {
    @Override public List<String> list(String table) {
        if (!Set.of("category", "author", "book", "student", "loan").contains(table)) throw new IllegalArgumentException("Table invalide");
        String sql = switch (table) {
            case "category" -> "SELECT c.id, c.label, COUNT(b.id) AS book_count FROM category c LEFT JOIN book b ON b.category_id=c.id GROUP BY c.id,c.label ORDER BY c.label";
            case "author" -> "SELECT id, first_name, last_name, nationality FROM author ORDER BY last_name";
            case "book" -> "SELECT b.id,b.title,b.isbn,a.first_name || ' ' || a.last_name AS author,c.label AS category,b.available_copies,b.total_copies FROM book b JOIN author a ON a.id=b.author_id JOIN category c ON c.id=b.category_id ORDER BY b.title";
            case "student" -> "SELECT id, student_number, first_name, last_name, email FROM student ORDER BY last_name";
            default -> "SELECT id,student_id,book_id,loan_date,due_date,return_date,CASE WHEN return_date IS NULL AND due_date<CURRENT_DATE THEN CURRENT_DATE-due_date ELSE 0 END AS overdue_days FROM loan ORDER BY id DESC";
        };
        try (Connection c=DatabaseConnection.getConnection(); PreparedStatement p=c.prepareStatement(sql); ResultSet r=p.executeQuery()) {
            List<String> rows=new ArrayList<>(); ResultSetMetaData m=r.getMetaData();
            while(r.next()){StringJoiner j=new StringJoiner(" | "); for(int i=1;i<=m.getColumnCount();i++) j.add(String.valueOf(r.getObject(i))); rows.add(j.toString());}
            return rows;
        } catch(SQLException e){throw new DaoException("Lecture impossible : "+e.getMessage(),e);}
    }
    @Override public int execute(String sql,Object... values){
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement(sql)){
            bind(p,values); return p.executeUpdate();
        }catch(SQLException e){throw new DaoException("Opération impossible : "+e.getMessage(),e);}
    }
    @Override public long scalar(String sql,Object... values){
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement(sql)){
            bind(p,values);try(ResultSet r=p.executeQuery()){r.next();return r.getLong(1);}
        }catch(SQLException e){throw new DaoException("Calcul impossible : "+e.getMessage(),e);}
    }
    @Override public void addCategory(String label){execute("INSERT INTO category(label) VALUES (?)",label);}
    @Override public void updateCategory(int id,String label){execute("UPDATE category SET label=? WHERE id=?",label,id);}
    @Override public void deleteCategory(int id){execute("DELETE FROM category WHERE id=?",id);}
    @Override public void addAuthor(String lastName,String firstName,String nationality){execute("INSERT INTO author(last_name,first_name,nationality) VALUES (?,?,?)",lastName,firstName,nationality);}
    @Override public void updateAuthor(int id,String lastName,String firstName,String nationality){execute("UPDATE author SET last_name=?,first_name=?,nationality=? WHERE id=?",lastName,firstName,nationality,id);}
    @Override public void deleteAuthor(int id){execute("DELETE FROM author WHERE id=?",id);}
    @Override public void addBook(String isbn,String title,Integer year,String publisher,Integer pages,int total,int categoryId,int authorId){
        execute("INSERT INTO book(isbn,title,publication_year,publisher,page_count,total_copies,available_copies,category_id,author_id) VALUES (?,?,?,?,?,?,?, ?,?)",isbn,title,year,publisher,pages,total,total,categoryId,authorId);
    }
    @Override public void updateBook(int id,String title,String publisher,int total){execute("UPDATE book SET title=?,publisher=?,total_copies=?,available_copies=available_copies+(?-total_copies) WHERE id=? AND available_copies+(?-total_copies) BETWEEN 0 AND ?",title,publisher,total,total,id,total,total);}
    @Override public void deleteBook(int id){if(scalar("SELECT COUNT(*) FROM loan WHERE book_id=? AND return_date IS NULL",id)>0)throw new IllegalStateException("Suppression refusée : emprunt en cours.");execute("DELETE FROM book WHERE id=?",id);}
    @Override public void addStudent(String number,String lastName,String firstName,String email,String program,String level){execute("INSERT INTO student(student_number,last_name,first_name,email,program,level) VALUES (?,?,?,?,?,?)",number,lastName,firstName,email,program,level);}
    @Override public void updateStudent(int id,String lastName,String firstName,String email,String program,String level){execute("UPDATE student SET last_name=?,first_name=?,email=?,program=?,level=? WHERE id=?",lastName,firstName,email,program,level,id);}
    @Override public void deleteStudent(int id){execute("DELETE FROM student WHERE id=?",id);}
    @Override public List<String> searchAuthors(String name){return queryStrings("SELECT id,first_name,last_name,nationality FROM author WHERE LOWER(last_name) LIKE LOWER(?) ORDER BY last_name","%"+name+"%");}
    @Override public List<String> searchBooks(String term){return queryStrings("SELECT b.id,b.title,b.isbn,a.first_name || ' ' || a.last_name AS author,c.label AS category FROM book b JOIN author a ON a.id=b.author_id JOIN category c ON c.id=b.category_id WHERE b.title ILIKE ? OR b.isbn ILIKE ? OR a.last_name ILIKE ? OR c.label ILIKE ? ORDER BY b.title","%"+term+"%","%"+term+"%","%"+term+"%","%"+term+"%");}
    @Override public List<String> searchStudents(String term){return queryStrings("SELECT id,student_number,first_name,last_name,email FROM student WHERE student_number ILIKE ? OR last_name ILIKE ? ORDER BY last_name","%"+term+"%","%"+term+"%");}
    @Override public List<String> booksByAuthor(int id){return queryStrings("SELECT id,title,isbn FROM book WHERE author_id=? ORDER BY title",id);}
    @Override public List<String> studentHistory(int id){return queryStrings("SELECT l.id,b.title,l.loan_date,l.due_date,l.return_date FROM loan l JOIN book b ON b.id=l.book_id WHERE l.student_id=? ORDER BY l.loan_date DESC",id);}
    private List<String> queryStrings(String sql,Object... values){
        try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement(sql)){bind(p,values);try(ResultSet r=p.executeQuery()){List<String> out=new ArrayList<>();ResultSetMetaData m=r.getMetaData();while(r.next()){StringJoiner j=new StringJoiner(" | ");for(int i=1;i<=m.getColumnCount();i++)j.add(String.valueOf(r.getObject(i)));out.add(j.toString());}return out;}}
        catch(SQLException e){throw new DaoException("Recherche impossible : "+e.getMessage(),e);}
    }
    @Override public long availableCopies(Connection c,int id)throws SQLException{return count(c,"SELECT available_copies FROM book WHERE id=?",id);}
    @Override public long currentLoans(Connection c,int id)throws SQLException{return count(c,"SELECT COUNT(*) FROM loan WHERE student_id=? AND return_date IS NULL",id);}
    @Override public long overdueLoans(Connection c,int id)throws SQLException{return count(c,"SELECT COUNT(*) FROM loan WHERE student_id=? AND return_date IS NULL AND due_date<CURRENT_DATE",id);}
    @Override public int returnLoan(Connection c,int id)throws SQLException{try(PreparedStatement p=c.prepareStatement("UPDATE loan SET return_date=CURRENT_DATE WHERE id=? AND return_date IS NULL")){p.setInt(1,id);return p.executeUpdate();}}
    @Override public long count(Connection c,String sql,Object... values)throws SQLException{
        try(PreparedStatement p=c.prepareStatement(sql)){bind(p,values);try(ResultSet r=p.executeQuery()){r.next();return r.getLong(1);}}
    }
    @Override public int borrow(Connection c,int studentId,int bookId)throws SQLException{
        try(PreparedStatement p=c.prepareStatement("INSERT INTO loan(student_id,book_id,loan_date,due_date) VALUES (?, ?, CURRENT_DATE, CURRENT_DATE + 14)",Statement.RETURN_GENERATED_KEYS)){
            p.setInt(1,studentId);p.setInt(2,bookId);p.executeUpdate();try(ResultSet k=p.getGeneratedKeys()){return k.next()?k.getInt(1):0;}
        }
    }
    @Override public int changeStock(Connection c,int bookId,int delta)throws SQLException{
        try(PreparedStatement p=c.prepareStatement("UPDATE book SET available_copies=available_copies + ? WHERE id=? AND available_copies + ? BETWEEN 0 AND total_copies")){
            p.setInt(1,delta);p.setInt(2,bookId);p.setInt(3,delta);return p.executeUpdate();
        }
    }
    private static void bind(PreparedStatement p,Object... values)throws SQLException{for(int i=0;i<values.length;i++)p.setObject(i+1,values[i]);}
}
