package sn.isi.biblio.model;
import java.time.LocalDate;
public record Loan(Integer id, Integer studentId, Integer bookId, LocalDate loanDate, LocalDate dueDate, LocalDate returnDate, Integer penalty) {
    @Override public String toString(){ return id + " - étudiant " + studentId + ", livre " + bookId + ", échéance " + dueDate + (returnDate == null ? " (en cours)" : " (rendu)"); }
}
