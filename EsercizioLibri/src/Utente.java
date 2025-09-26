
import java.sql.*;
import java.util.ArrayList;

enum TipoUtenza {
    AMMINISTRATORE,
    LETTORE
}


public class Utente {
    int id;
    String email;
    String password;
    String nomeUtente;
    String immagineProfilo;
    TipoUtenza tipoUtenza;
    LoginRegistrazione lr;
    static UpDownload ud = new UpDownload();

    private static final String URL = "jdbc:mysql://localhost:3307/new_schema?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "password";

    public Utente(int id, String email, String password, String nomeUtente, String immagineProfilo, TipoUtenza tipoUtenza) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.nomeUtente = nomeUtente;
        this.immagineProfilo = immagineProfilo;
        this.tipoUtenza = tipoUtenza;
        lr = new LoginRegistrazione();
    }

    public Utente() {
        lr = new LoginRegistrazione();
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

    public TipoUtenza getTipoUtenza() {
        return tipoUtenza;
    }

    public String getNomeUtente() {
        return nomeUtente;
    }

    public void setNomeUtente(String nomeUtente) {
        this.nomeUtente = nomeUtente;
    }

    public void setImmagineProfilo(String immagineProfilo) {
        this.immagineProfilo = immagineProfilo;
    }

    public int getId() {
        return id;
    }

    //METODI

    public void modificaNomeUtente(Utente utentecorrente) throws SQLException {

        System.out.println("Scegli il tuo nuovo nome utente");
        String nuovoNome = Input.scr.nextLine();

        if (lr.CheckNomeUtente(nuovoNome)) {
            try (Connection c = DriverManager.getConnection(URL, USER, PASSWORD)) {
                Statement s = c.createStatement();

                String q = "UPDATE Utente SET nomeUtente = '" + nuovoNome + "' WHERE id = " + utentecorrente.getId() + "";
                s.executeUpdate(q);
                utentecorrente.setNomeUtente(nuovoNome);
                System.out.println("Nome utente modificato correttamente");

            } catch (SQLException e) {
                throw new SQLException(e.getMessage());
            }
        }
    }

    public void modificaEmail(Utente utenteloggato) throws SQLException {

        String email;
        do {
            System.out.println("Per modificare la mail inserisci la tua mail attuale");
            email = Input.scr.nextLine().trim();
        } while (!lr.checkEmail(email, false)||email.isBlank());

        String passw;
        do {
            System.out.println("Ora inserisci la tua password");
            passw = Input.scr.nextLine();
        } while (!lr.checkPassword(email, passw, false)||passw.isBlank());

        String nuovaE;
        do {
            System.out.println("Ora inserisci la nuova email");
            nuovaE = Input.scr.nextLine();
        } while (!lr.checkEmail(nuovaE, true)||nuovaE.isBlank());
        try (Connection c = DriverManager.getConnection(URL, USER, PASSWORD)) {
            Statement s = c.createStatement();

            String q = "UPDATE Utente SET email = '" + nuovaE + "' where id = '" + utenteloggato.getId() + "'";
            s.executeUpdate(q);
            utenteloggato.setEmail(nuovaE);
            System.out.println("Email modificata con successo");
        } catch (SQLException e) {
            throw new SQLException(e.getMessage());
        }
    }

    public void modificaPassword(Utente utenteloggato) throws SQLException {

        String vecchiap;
        do {
            System.out.println("Ora inserisci la vecchia password");
            vecchiap = Input.scr.nextLine();
        } while (!lr.checkPassword( utenteloggato.getEmail(),vecchiap, false)||vecchiap.isBlank());

        String nuovap;
        do {
            System.out.println("Ora inserisci la nuova password");
            nuovap = Input.scr.nextLine();
        } while (!lr.checkPassword(utenteloggato.getEmail(),nuovap, true)||nuovap.isBlank());

        try (Connection c = DriverManager.getConnection(URL, USER, PASSWORD)) {
            Statement s = c.createStatement();

            String q = "UPDATE Utente SET password = '" + nuovap + "' where id = " + utenteloggato.getId() + "";
            s.executeUpdate(q);
            utenteloggato.setPassword(nuovap);
            System.out.println("Password modificata correttamente");
        } catch (SQLException e) {
            throw new SQLException(e.getMessage());
        }
    }

    public void modificaImmagineProfilo(Utente utenteloggato) throws SQLException {
        System.out.println("Aggiungi il path per l'immagine del profilo");
        String fotoP;
        do {
            fotoP = Input.scr.nextLine();
        } while (ud.caricaFoto(fotoP));
        System.out.println("Inserisci il tuo nome utente per guardare l'immagine caricata");
        String nomeUtente = Input.scr.nextLine();
        try (Connection c = DriverManager.getConnection(URL, USER, PASSWORD)) {
            Statement s = c.createStatement();

            String q = "UPDATE Utente SET immagineProfilo = '" + fotoP + "' where nomeUtente = '" + nomeUtente + "'";
            s.executeUpdate(q);
            utenteloggato.setImmagineProfilo(fotoP);
            System.out.println("Foto aggiornata correttamente per l'utente: " + nomeUtente);
            ud.mostraFoto(fotoP);

        } catch (SQLException e) {
            throw new SQLException(e.getMessage());
        }
    }

    public static boolean checkEsisteLibro(String titolo, String autore) throws SQLException {
        try (Connection c = DriverManager.getConnection(URL, USER, PASSWORD)) {
            Statement s = c.createStatement();
            String qEsiste = "SELECT EXISTS(SELECT * FROM Libro WHERE LOWER(TRIM(titolo)) = LOWER('" + titolo + "') AND LOWER(TRIM(autore)) = LOWER('" + autore + "')) AS esiste";
            ResultSet rs = s.executeQuery(qEsiste);
            if (rs.next()) {
                boolean esiste = rs.getBoolean("esiste");
                if (esiste) {
                    System.out.println("Libro già presente!");
                    return true;
                } else {
                    return false;
                }
            }
        } catch (SQLException e) {
            throw new SQLException(e.getMessage());
        }
        return false;
    }

    public static void cercaLibro() throws SQLException {
        System.out.println("Scrivi il titolo del libro che stai cercando:");
        String titolo = Input.scr.nextLine();
        System.out.println("Scrivi ora l'autore: ");
        String autore = Input.scr.nextLine();
        if (checkEsisteLibro(titolo,autore)) {
            int idLibro = 0;
            try (Connection c = DriverManager.getConnection(URL, USER, PASSWORD)) {
                Statement s = c.createStatement();

                String q1 = "SELECT idLibro, titolo, autore, copertina, ce FROM Libro " +
                        "WHERE LOWER(TRIM(titolo)) = '" + titolo + "' AND LOWER(TRIM(autore)) = '" + autore + "'";
                ResultSet rs = s.executeQuery(q1);

                if (rs.next()) {
                    idLibro = rs.getInt("idLibro");

                    System.out.println("Titolo: " + rs.getString("titolo"));
                    System.out.println("Autore: " + rs.getString("autore"));
                    System.out.println("Copertina: " + rs.getString("copertina"));
                    ud.mostraFoto(rs.getString("copertina"));
                    System.out.println("CE: " + rs.getString("ce"));
                    System.out.println("idLibro: " + idLibro);

                } else {
                    System.out.println("Libro non trovato");
                }
            } catch (SQLException e) {
                throw new SQLException(e.getMessage());
            }
        }else{
            System.out.println("Titolo o autore errati, riprova!");
        }
    }

}




