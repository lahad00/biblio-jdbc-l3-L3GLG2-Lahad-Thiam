package sn.isi.biblio.model;
public record Author(Integer id, String lastName, String firstName, String nationality) { @Override public String toString(){ return id + " - " + firstName + " " + lastName; } }
