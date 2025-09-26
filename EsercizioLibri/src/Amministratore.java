import java.sql.*;

public class Amministratore extends Utente {
    String casaEditrice;

    private static final String URL = "jdbc:mysql://localhost:3307/new_schema?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "password";

    public Amministratore(int id, String email, String password, String nomeUtente, String immagineProfilo, TipoUtenza tipoUtenza, String casaEditrice) {
        super(id, email, password, nomeUtente, immagineProfilo, tipoUtenza);
        this.casaEditrice = casaEditrice;
    }

    public Amministratore() {
    }

    @Override
    public String toString() {
        return "Amministratore{" +
                "casaEditrice='" + casaEditrice + '\'' +
                ", id=" + id +
                ", email='" + email + '\'' +
                ", password='" + password + '\'' +
                ", nomeUtente='" + nomeUtente + '\'' +
                ", immagineProfilo='" + immagineProfilo + '\'' +
                ", tipoUtenza=" + tipoUtenza +
                '}';
    }



    public void aggiungiLibroCatalogo(Utente utenteloggato) throws SQLException {
        System.out.println("Scrivi le informazioni del libro che vuoi aggiungere: Titolo");
        String titolo = Input.scr.nextLine();
        System.out.println("Autore");
        String autore = Input.scr.nextLine();
        System.out.println("Aggiungi il path per copertina");
        String copertina = Input.scr.nextLine();
        ud.caricaFoto(copertina);
        System.out.println("Aggiungi la CE");
        String ce = Input.scr.nextLine();

        try (Connection c = DriverManager.getConnection(URL, USER, PASSWORD)) {
            Statement s = c.createStatement();
           if(!checkEsisteLibro(titolo,autore)) {
               String q = "INSERT INTO `Libro` (titolo, autore, copertina, ce , idUtente) VALUES" +
                       "('" + titolo + "', '" + autore + "', '" + copertina + "',  '" + ce + "', "+utenteloggato.getId()+")";
               s.executeUpdate(q);
               String q2 = "SELECT * FROM `Libro` WHERE titolo = '" + titolo + "' AND autore = '" + autore + "'";
               ResultSet result = s.executeQuery(q2);
               if (result.next()) {
                   System.out.println("IdLibro: " + result.getInt("idLibro"));
                   System.out.println("Titolo: " + result.getString("titolo"));
                   System.out.println("Autore: " + result.getString("autore"));
                   System.out.println("copertina: " + ud.mostraFoto(result.getString("copertina")));
                   System.out.println("mediaVoti: " + result.getString("mediaVoti"));
                   System.out.println("CE: " + result.getString("ce"));
               } else {
                   System.out.println("Errore nel caricamento del libro");
               }
           }
        } catch (SQLException e) {
            throw new SQLException(e.getMessage());
        }
    }

    public void eliminaLibro() throws SQLException {
        System.out.println("Scrivi il titolo del libro che vuoi eliminare: ");
        String titolo = Input.scr.nextLine();
        System.out.println("Ora scrivi l'autore:");
        String autore = Input.scr.nextLine();

        try (Connection c = DriverManager.getConnection(URL, USER, PASSWORD)) {
            Statement s = c.createStatement();
            if(checkEsisteLibro(titolo,autore)) {
                String q = "DELETE FROM `Libro` WHERE titolo = '" + titolo + "' AND autore = '" + autore + "' ";
                s.executeQuery(q);
                System.out.println("Libro eliminato correttamente");
            }else {
                System.out.println("Libro non trovato");
            }
        } catch (SQLException e) {
            throw new SQLException(e.getMessage());
        }

    }
}
