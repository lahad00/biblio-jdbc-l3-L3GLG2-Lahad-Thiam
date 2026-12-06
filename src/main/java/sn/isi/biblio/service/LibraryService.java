package sn.isi.biblio.service;

import sn.isi.biblio.dao.*;
import java.math.BigDecimal;
import java.util.List;

public class LibraryService {
    private final LibraryDao dao=new LibraryDaoImpl();
    private final StatsDaoImpl stats=new StatsDaoImpl();
    private final LoanService loans=new LoanService(dao);
    public List<String> list(String table){return dao.list(table);}
    public void addCategory(String label){if(label==null||label.isBlank())throw new IllegalArgumentException("Le libellé est obligatoire.");dao.addCategory(label.trim());}
    public void updateCategory(int id,String label){dao.updateCategory(id,label.trim());}
    public void deleteCategory(int id){if(dao.scalar("SELECT COUNT(*) FROM book WHERE category_id=?",id)>0)throw new IllegalStateException("Suppression refusée : la catégorie contient des livres.");dao.deleteCategory(id);}
    public void addAuthor(String last,String first,String nationality){dao.addAuthor(last,first,nationality);}
    public void updateAuthor(int id,String last,String first,String nationality){dao.updateAuthor(id,last,first,nationality);}
    public void deleteAuthor(int id){dao.deleteAuthor(id);}
    public void addBook(String isbn,String title,Integer year,String publisher,Integer pages,int total,int category,int author){if(total<0)throw new IllegalArgumentException("Le stock total doit être positif ou nul.");dao.addBook(isbn,title,year,publisher,pages,total,category,author);}
    public void updateBook(int id,String title,String publisher,int total){dao.updateBook(id,title,publisher,total);}
    public void deleteBook(int id){dao.deleteBook(id);}
    public void addStudent(String number,String last,String first,String email,String program,String level){if(!List.of("L1","L2","L3","M1","M2").contains(level))throw new IllegalArgumentException("Niveau attendu : L1, L2, L3, M1 ou M2.");dao.addStudent(number,last,first,email,program,level);}
    public void updateStudent(int id,String last,String first,String email,String program,String level){dao.updateStudent(id,last,first,email,program,level);}
    public void deleteStudent(int id){dao.deleteStudent(id);}
    public List<String> searchAuthors(String s){return dao.searchAuthors(s);} public List<String> searchBooks(String s){return dao.searchBooks(s);} public List<String> searchStudents(String s){return dao.searchStudents(s);}
    public List<String> booksByAuthor(int id){return dao.booksByAuthor(id);} public List<String> studentHistory(int id){return dao.studentHistory(id);}
    public int borrow(int student,int book){return loans.borrow(student,book);} public void returnBook(int loan,int book){loans.returnBook(loan,book);}
    public List<String> topBooks(){return stats.topBorrowedBooks(5);} public List<String> loansByCategory(){return stats.loansByCategory();} public List<String> topStudents(){return stats.topStudents(5);} public BigDecimal occupancy(){return stats.occupancyRate();}
}
