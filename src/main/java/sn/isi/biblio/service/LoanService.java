package sn.isi.biblio.service;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.dao.LibraryDao;
import sn.isi.biblio.exception.BusinessRuleException;
import java.sql.*;

public class LoanService {
    private final LibraryDao dao;
    public LoanService(LibraryDao dao){this.dao=dao;}
    public int borrow(int studentId,int bookId){
        try(Connection c=DatabaseConnection.getConnection()){
            c.setAutoCommit(false);
            try{
                if(dao.availableCopies(c,bookId)<1)throw new BusinessRuleException("Aucun exemplaire disponible.");
                if(dao.currentLoans(c,studentId)>=3)throw new BusinessRuleException("L'étudiant a déjà 3 emprunts en cours.");
                if(dao.overdueLoans(c,studentId)>0)throw new BusinessRuleException("L'étudiant a un emprunt en retard.");
                int id=dao.borrow(c,studentId,bookId); if(dao.changeStock(c,bookId,-1)!=1)throw new BusinessRuleException("Stock indisponible."); c.commit();return id;
            }catch(Exception e){c.rollback();throw e;}
        }catch(BusinessRuleException e){throw e;}catch(Exception e){throw new IllegalStateException("Emprunt impossible : "+e.getMessage(),e);}
    }
    public void returnBook(int loanId,int bookId){
        try(Connection c=DatabaseConnection.getConnection()){
            c.setAutoCommit(false);
            try{
                if(dao.returnLoan(c,loanId)!=1)throw new BusinessRuleException("Emprunt introuvable ou déjà rendu.");
                if(dao.changeStock(c,bookId,1)!=1)throw new BusinessRuleException("Impossible de remettre le stock à jour.");c.commit();
            }catch(Exception e){c.rollback();throw e;}
        }catch(BusinessRuleException e){throw e;}catch(Exception e){throw new IllegalStateException("Retour impossible : "+e.getMessage(),e);}
    }
}
