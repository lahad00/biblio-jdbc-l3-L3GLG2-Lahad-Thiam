package sn.isi.biblio;

import sn.isi.biblio.service.LibraryService;
import java.math.RoundingMode;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner IN=new Scanner(System.in);
    private static final LibraryService SERVICE=new LibraryService();
    public static void main(String[] args){
        while(true){
            System.out.println("\n=== BiblioJDBCL3 ===\n1 Catégories\n2 Auteurs\n3 Livres\n4 Étudiants\n5 Emprunts\n6 Statistiques\n0 Quitter");
            switch(read("Votre choix : ")){case 1->categories();case 2->authors();case 3->books();case 4->students();case 5->loans();case 6->stats();case 0->{System.out.println("Au revoir.");return;}default->System.out.println("Choix invalide.");}
        }
    }
    private static void categories(){module("category");System.out.println("1 Ajouter  2 Modifier  3 Supprimer");int x=read("Action : ");if(x==1)run(()->SERVICE.addCategory(readText("Libellé : ")));else if(x==2)run(()->SERVICE.updateCategory(read("ID : "),readText("Nouveau libellé : ")));else if(x==3)run(()->SERVICE.deleteCategory(read("ID : ")));}
    private static void authors(){module("author");System.out.println("1 Ajouter  2 Modifier  3 Supprimer  4 Rechercher nom  5 Livres d'un auteur");int x=read("Action : ");if(x==1)run(()->SERVICE.addAuthor(readText("Nom : "),readText("Prénom : "),readText("Nationalité : ")));else if(x==2)run(()->SERVICE.updateAuthor(read("ID : "),readText("Nom : "),readText("Prénom : "),readText("Nationalité : ")));else if(x==3)run(()->SERVICE.deleteAuthor(read("ID : ")));else if(x==4)run(()->show(SERVICE.searchAuthors(readText("Nom à chercher : "))));else if(x==5)run(()->show(SERVICE.booksByAuthor(read("ID auteur : "))));}
    private static void books(){module("book");System.out.println("1 Ajouter  2 Rechercher titre/ISBN  3 Modifier titre/éditeur/stock  4 Supprimer");int x=read("Action : ");if(x==1)run(()->SERVICE.addBook(readText("ISBN : "),readText("Titre : "),read("Année : "),readText("Éditeur : "),read("Pages : "),read("Stock total : "),read("ID catégorie : "),read("ID auteur : ")));else if(x==2)run(()->show(SERVICE.searchBooks(readText("Mot-clé : "))));else if(x==3)run(()->SERVICE.updateBook(read("ID livre : "),readText("Titre : "),readText("Éditeur : "),read("Stock total : ")));else if(x==4)run(()->SERVICE.deleteBook(read("ID : ")));}
    private static void students(){module("student");System.out.println("1 Ajouter  2 Rechercher matricule/nom  3 Modifier  4 Supprimer  5 Historique");int x=read("Action : ");if(x==1)run(()->SERVICE.addStudent(readText("Matricule : "),readText("Nom : "),readText("Prénom : "),readText("Email : "),readText("Filière : "),readText("Niveau L1-M2 : ")));else if(x==2)run(()->show(SERVICE.searchStudents(readText("Matricule ou nom : "))));else if(x==3)run(()->SERVICE.updateStudent(read("ID : "),readText("Nom : "),readText("Prénom : "),readText("Email : "),readText("Filière : "),readText("Niveau : ")));else if(x==4)run(()->SERVICE.deleteStudent(read("ID : ")));else if(x==5)run(()->show(SERVICE.studentHistory(read("ID étudiant : "))));}
    private static void loans(){module("loan");System.out.println("1 Enregistrer emprunt  2 Enregistrer retour");int x=read("Action : ");if(x==1)run(()->System.out.println("Emprunt créé, ID="+SERVICE.borrow(read("ID étudiant : "),read("ID livre : "))));else if(x==2)run(()->SERVICE.returnBook(read("ID emprunt : "),read("ID livre : ")));}
    private static void stats(){run(()->{System.out.println("1 Livres les plus empruntés");show(SERVICE.topBooks());System.out.println("2 Emprunts par catégorie");show(SERVICE.loansByCategory());System.out.println("3 Étudiants les plus actifs");show(SERVICE.topStudents());System.out.println("4 Taux d'occupation : "+SERVICE.occupancy().setScale(1,RoundingMode.HALF_UP)+" %");});}
    private static void module(String table){run(()->show(SERVICE.list(table)));}
    private static int read(String prompt){while(true){try{return Integer.parseInt(readText(prompt));}catch(NumberFormatException e){System.out.println("Entrez un nombre entier.");}}}
    private static String readText(String prompt){System.out.print(prompt);return IN.nextLine().trim();}
    private static void show(List<String> rows){if(rows.isEmpty())System.out.println("Aucun résultat.");else rows.forEach(System.out::println);}
    private static void run(Runnable action){try{action.run();}catch(RuntimeException e){System.out.println("Erreur : "+e.getMessage());}}
}
