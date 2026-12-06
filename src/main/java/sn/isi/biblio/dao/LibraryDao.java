package sn.isi.biblio.dao;

import java.sql.Connection;
import java.util.List;

public interface LibraryDao {
    List<String> list(String table);
    int execute(String sql, Object... values);
    long scalar(String sql, Object... values);
    void addCategory(String label); void updateCategory(int id,String label); void deleteCategory(int id);
    void addAuthor(String lastName,String firstName,String nationality); void updateAuthor(int id,String lastName,String firstName,String nationality); void deleteAuthor(int id);
    void addBook(String isbn,String title,Integer year,String publisher,Integer pages,int total,int categoryId,int authorId);
    void updateBook(int id,String title,String publisher,int total); void deleteBook(int id);
    void addStudent(String number,String lastName,String firstName,String email,String program,String level);
    void updateStudent(int id,String lastName,String firstName,String email,String program,String level); void deleteStudent(int id);
    List<String> searchAuthors(String name); List<String> searchBooks(String term); List<String> searchStudents(String term);
    List<String> booksByAuthor(int authorId); List<String> studentHistory(int studentId);
    int returnLoan(Connection connection,int loanId) throws Exception;
    long availableCopies(Connection connection,int bookId) throws Exception;
    long currentLoans(Connection connection,int studentId) throws Exception;
    long overdueLoans(Connection connection,int studentId) throws Exception;
    int borrow(Connection connection, int studentId, int bookId) throws Exception;
    int changeStock(Connection connection, int bookId, int delta) throws Exception;
    long count(Connection connection, String sql, Object... values) throws Exception;
}
