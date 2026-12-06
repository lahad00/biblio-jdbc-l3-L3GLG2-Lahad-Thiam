package sn.isi.biblio.model;
public record Category(Integer id, String label) { @Override public String toString(){ return id + " - " + label; } }
