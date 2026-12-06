package sn.isi.biblio.model;
public record Student(Integer id, String studentNumber, String lastName, String firstName, String email, String program, String level) {
    @Override public String toString(){ return id + " - " + firstName + " " + lastName + " [" + studentNumber + "]"; }
}
