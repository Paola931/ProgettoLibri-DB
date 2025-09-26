import java.sql.*;
import java.util.ArrayList;

public class Lettore extends Utente {

    private static final String URL = "jdbc:mysql://localhost:3307/new_schema?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "password";


    public Lettore(int id, String nomeUtente, String email, String password, TipoUtenza tipoUtenza, String immagineProfilo) {
        super(id, email, password, nomeUtente, immagineProfilo, tipoUtenza);
    }

    public Lettore() {
    }

    public String getNomeUtente() {
        return nomeUtente;
    }

    public void setNomeUtente(String nomeUtente) {
        this.nomeUtente = nomeUtente;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public String toString() {
        return "Lettore{" +
                "tipoUtenza=" + tipoUtenza +
                ", immagineProfilo='" + immagineProfilo + '\'' +
                ", nomeUtente='" + nomeUtente + '\'' +
                ", password='" + password + '\'' +
                ", email='" + email + '\'' +
                ", id=" + id +
                '}';
    }


    //METODI

    private boolean checkVoto(double voto) {
        if (!(voto > 1) || !(voto <= 5)) {
            System.out.println("Il voto deve essere tra 1 e 5");
            return false;
        } else {
            System.out.println("Grazie per aver votato!");
            return true;
        }
    }

    double voto;

    public void AggiungiLibriLetti(Utente utenteloggato) throws SQLException {
        try (Connection c = DriverManager.getConnection(URL, USER, PASSWORD)) {
            Statement s = c.createStatement();

            Utente.cercaLibro();

            System.out.println("Inderisci l'ID del libro per aggiungerlo alla lista dei libri letti");
            int idLibro = Input.scr.nextInt();
            Input.scr.nextLine();

            if(checkLibriLetti(idLibro)) {

                System.out.println("Prima di continuare: ");
                System.out.println("Dai un voto a questo libro da 1 a 5");
                voto = Input.scr.nextInt();
                Input.scr.nextLine();

                if (checkVoto(voto)) {
                    String q = "INSERT INTO LibriLetti (idUtente, idLibro, voto) " +
                                "VALUES (" + utenteloggato.getId() + ", '" + idLibro + "', '" + voto + "')";
                    s.executeUpdate(q);
                    System.out.println("Libro aggiunto ai libri letti");

                    double media = Libro.getMediaVoti();
                    String q2 = "UPDATE Libro SET mediaVoti = '" + media + "' WHERE idLibro = '" + idLibro + "'";
                    s.executeUpdate(q2);
                }
            }
        } catch (SQLException e) {
            throw new SQLException(e.getMessage());
        }
    }

    public void AggiungiListaDesideri(Utente utenteloggato) throws SQLException {

        try (Connection c = DriverManager.getConnection(URL, USER, PASSWORD)) {
            Statement s = c.createStatement();

            Utente.cercaLibro();

            System.out.println("Inderisci l'ID del libro per aggiungerlo alla lista desideri");
            int idLibro = Input.scr.nextInt();
            Input.scr.nextLine();

            if (checkListaDesideri(idLibro)) {
                String q = "INSERT INTO ListaDesideri (idUtente, idLibro) " +
                        "VALUES ( " + utenteloggato.getId() + " ,'" + idLibro + "')";
                s.executeUpdate(q);
                System.out.println("Libro aggiunto alla lista desideri!");
            } else {
                System.out.println("Errore con l'ID");
            }
        } catch (SQLException e) {
            throw new SQLException(e.getMessage());
        }
    }

    private boolean checkLibriLetti(int idLibro) throws SQLException {
        try (Connection c = DriverManager.getConnection(URL, USER, PASSWORD)) {

            Statement s = c.createStatement();
            String q = "SELECT EXISTS (SELECT * FROM LibriLetti  WHERE idLibro = '" + idLibro + "') AS esiste ;";
            ResultSet rs = s.executeQuery(q);

            if (rs.next()) {

                boolean esiste = rs.getBoolean("esiste");
                if (esiste) {
                    System.out.println("Libro già presente nella tua lista dei libri letti");
                    return false;
                }else{
                   return true;
                }
            }

        } catch (SQLException e) {
            throw new SQLException(e.getMessage());
        }
        return false;
    }

    private boolean checkListaDesideri(int idLibro) throws SQLException {
        try (Connection c = DriverManager.getConnection(URL, USER, PASSWORD)) {

            Statement s = c.createStatement();
            String q = "SELECT EXISTS (SELECT * FROM ListaDesideri  WHERE idLibro = '" + idLibro + "') AS esiste ;";
            ResultSet rs = s.executeQuery(q);

            if (rs.next()) {

                boolean esiste = rs.getBoolean("esiste");
                if (esiste) {
                    System.out.println("Libro già presente nella tua lista desideri");
                    return false;
                } else {
                    return true;
                }
            }

        } catch (SQLException e) {
            throw new SQLException(e.getMessage());
        }
        return false;
    }

    public ArrayList<String> visioneLibriLetti(Utente utenteloggato) throws Exception {
         ArrayList<String> libriLetti = new ArrayList<>();
        try (Connection c = DriverManager.getConnection(URL, USER, PASSWORD)) {
            Statement s = c.createStatement();

            String q = "SELECT l.idLibro, l.titolo, l.autore, l.mediaVoti, l.ce FROM Libro  AS l " +
                    "JOIN LibriLetti AS ll on ll.idLibro = l.idLibro WHERE ll.idUtente = "+utenteloggato.getId()+"";
            ResultSet rs = s.executeQuery(q);
            while (rs.next()) {
                System.out.println("Libri Letti dall'utente " + utenteloggato.getNomeUtente() + ":");
                String libro = "idLibro: "+rs.getInt("idLibro") + " - " +
                       "Titolo: "+ rs.getString("titolo") + " - " +
                        "Autore: "+rs.getString("autore") + " - " +
                        "Media voti: "+rs.getDouble("mediaVoti") + " - " +
                        "Casa Editrice: "+rs.getString("ce");
                libriLetti.add(libro);
                System.out.println(libro);
            }

        } catch (SQLException e) {
            throw new SQLException(e.getMessage());
        }
        if(!libriLetti.isEmpty()) {
            return libriLetti;
        }else {
            throw new Exception("Non sono presenti libri nella lista");
        }
    }

    public ArrayList<String> visioneListaDesideri(Utente utenteloggato) throws Exception {
        ArrayList<String> listaDesideri = new ArrayList<>();
        try (Connection c = DriverManager.getConnection(URL, USER, PASSWORD)) {
            Statement s = c.createStatement();

            String q = "SELECT l.idLibro, l.titolo, l.autore, l.mediaVoti, l.ce FROM Libro  AS l " +
                    "JOIN ListaDesideri AS ld on ld.idLibro = l.idLibro WHERE ld.idUtente = "+utenteloggato.getId()+"";
            ResultSet rs = s.executeQuery(q);

            while (rs.next()) {
                System.out.println("Lista Desideri dell'utente " + utenteloggato.getNomeUtente() + ":");
                String libro = "idLibro: "+rs.getInt("idLibro") + " - " +
                        "Titolo: "+ rs.getString("titolo") + " - " +
                        "Autore: "+rs.getString("autore") + " - " +
                        "Media voti: "+rs.getDouble("mediaVoti") + " - " +
                        "Casa Editrice: "+rs.getString("ce");
                listaDesideri.add(libro);
                System.out.println(libro);
            }
        } catch (SQLException e) {
            throw new SQLException(e.getMessage());
        }
        if(listaDesideri.isEmpty()) {
            throw new Exception("Non sono presenti libri nella lista");
        }else {
            return listaDesideri;
        }
    }
}

