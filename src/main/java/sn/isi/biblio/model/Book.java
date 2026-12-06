package sn.isi.biblio.model;
public record Book(Integer id, String isbn, String title, Integer publicationYear, String publisher, Integer pageCount,
                   Integer totalCopies, Integer availableCopies, Integer categoryId, Integer authorId) {
    @Override public String toString(){ return id + " - " + title + " (" + availableCopies + "/" + totalCopies + " disponibles)"; }
}
