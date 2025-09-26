import java.sql.*;
import java.util.ArrayList;

public class LoginRegistrazione {

    private static final String URL = "jdbc:mysql://127.0.0.1:3307/new_schema?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "password";

    public LoginRegistrazione() {
    }

    //METODI

    public void Registrazione() throws SQLException {

        System.out.println("Per iniziare la tua registrazione scegli l'utenza: 1 Amministratore 2 Lettore");
        int utenza = Integer.parseInt(Input.scr.nextLine().trim());
        switch (utenza) {
            case 1:
                AmministratoreRegistrazione();
                break;
            case 2:
                LettoreRegistrazione();
                break;
            default:
                System.out.println("Puoi scegliere solo tra due tipi di utenza");
                break;
        }
    }


    public Utente Login() throws SQLException {
        Utente utenteLoggato = null;

        try (Connection c = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement s = c.createStatement()) {

            while (utenteLoggato == null) {
                System.out.println("Bentornato, inserisci le tue credenziali per accedere:");

                System.out.print("Email: ");
                String emailInput = Input.scr.nextLine().trim();

                if (!checkEmail(emailInput, false) || emailInput.isBlank()) {
                    continue;
                }

                System.out.print("Password: ");
                String passwordInput = Input.scr.nextLine().trim();

                if (!checkPassword(emailInput, passwordInput, false) || passwordInput.isBlank()) {
                    continue;
                }

                String q = "SELECT * FROM Utente " +
                        "WHERE LOWER(TRIM(email)) = LOWER('" + emailInput + "') " +
                        "AND TRIM(password) = '" + passwordInput + "'";

                try (ResultSet rs = s.executeQuery(q)) {
                    if (rs.next()) {
                        int id = rs.getInt("id");
                        String nomeUtente = rs.getString("nomeUtente");
                        String email = rs.getString("email");
                        String password = rs.getString("password");
                        String immagineProfilo = rs.getString("immagineProfilo");
                        TipoUtenza tipoEnum = TipoUtenza.valueOf(rs.getString("tipoUtenza").toUpperCase());
                        utenteLoggato = new Utente(id, email, password, nomeUtente, immagineProfilo, tipoEnum);
                        System.out.println("Login effettuato con successo! Benvenuto " + utenteLoggato.getNomeUtente());
                    } else {
                        System.out.println("Errore imprevisto: utente non trovato nel DB.");
                    }
                }
            }
        }

        return utenteLoggato;
    }

    public boolean checkEmail(String email, boolean isRegistrazione) throws SQLException {
        try (Connection c = DriverManager.getConnection(URL, USER, PASSWORD)) {
            Statement s = c.createStatement();
            String q = "SELECT EXISTS (SELECT * FROM Utente u WHERE u.email = '" + email + "') AS esiste ;";
            ResultSet rs = s.executeQuery(q);
            if (isRegistrazione) {
                if (rs.next()) {
                    boolean esiste = rs.getBoolean("esiste");
                    if (esiste) {
                        System.out.println("Email già esistente");
                        return false;
                    } else {
                        return true;
                    }
                }
            } else {
                if (rs.next()) {
                    boolean esiste = rs.getBoolean("esiste");
                    if (esiste) {
                        return true;
                    } else {
                        System.out.println("Email invalida");
                        return false;
                    }
                }
            }
        } catch (SQLException e) {
            throw new SQLException(e.getMessage());
        }
        return false;
    }


    public boolean checkPassword(String email, String password, boolean isRegistrazione) throws SQLException {

        if (isRegistrazione) {
            if (password.length() < 5) {
                System.out.println("La password deve contenere almeno 5 caratteri");
                return false;
            }
            return true;
        } else {
            try (Connection c = DriverManager.getConnection(LoginRegistrazione.URL, USER, PASSWORD)) {
                Statement s = c.createStatement();
                String q = "SELECT EXISTS (SELECT * FROM Utente u WHERE u.password = '" + password + "' AND u.email = '" + email + "') AS esiste ;";
                ResultSet rs = s.executeQuery(q);

                if (rs.next()) {
                    boolean esiste = rs.getBoolean("esiste");
                    if (esiste) {
                        return true;
                    } else {
                        System.out.println("Email o Password invalidi");
                        return false;
                    }
                }
            } catch (SQLException e) {
                throw new SQLException(e.getMessage());
            }
        }
        return false;
    }


    private boolean checkCE(String casaE) throws SQLException {
        try (Connection c = DriverManager.getConnection(URL, USER, PASSWORD)) {
            if (casaE.isBlank()) {
                System.out.println("Devi inserire la tua casa editrice");
                return true;
            }
            if (casaE != null) {
                Statement s = c.createStatement();
                String q = "SELECT EXISTS (SELECT 1 FROM Utente WHERE ce = '" + casaE + "') AS esiste ;";
                ResultSet rs = s.executeQuery(q);

                if (rs.next()) {
                    boolean esiste = rs.getBoolean("esiste");
                    if (esiste) {
                        System.out.println("Casa Editrice già presente");
                    } else {
                        return false;
                    }
                }
            }
        } catch (SQLException e) {
            throw new SQLException(e.getMessage());
        }
        return false;
    }

    public boolean CheckNomeUtente(String nUtente) throws SQLException {
        try (Connection c = DriverManager.getConnection(URL, USER, PASSWORD)) {
            Statement s = c.createStatement();
            String q = "SELECT EXISTS (SELECT 1 FROM Utente WHERE nomeUtente = '" + nUtente + "') AS esiste ;";
            ResultSet rs = s.executeQuery(q);
            if (nUtente.isBlank()) {
                System.out.println("Devi inserire un nome utente");
                return false;
            }

            if (rs.next()) {
                boolean esiste = rs.getBoolean("esiste");
                if (esiste) {
                    System.out.println("Nome utente già presente");
                    return false;
                } else {
                    System.out.println("Nome utente disponibile");
                    return true;
                }
            }

        } catch (SQLException e) {
            throw new SQLException(e.getMessage());
        }
        return false;
    }

    public void AmministratoreRegistrazione() throws SQLException {

        String email;
        do {
            System.out.println("Inserisci la tua email:");
            email = Input.scr.nextLine().trim();
        } while (checkEmail(email, true));

        String nome;
        do {
            System.out.println("Il tuo nome e cognome separati da un punto");
            System.out.println("ATTENZIONE");
            System.out.println("Questo dato non potrà più essere modificato");
            nome = Input.scr.nextLine().trim();
        } while (CheckNomeUtente(nome));

        String password;
        do {
            System.out.println("Ora imposta una password con almeno 10 caratteri");
            password = Input.scr.nextLine().trim();
        } while (!checkPassword("", password, true));

        String CE;
        do {
            System.out.println("Ora scrivi la CE a cui appartieni");
            CE = Input.scr.nextLine().trim();
        } while (checkCE(CE));

        try (Connection c = DriverManager.getConnection(URL, USER, PASSWORD)) {

            Statement s = c.createStatement();
            String q = "INSERT INTO `Utente` (email, password, nomeUtente, immagineProfilo, TipoUtenza, CE) VALUES" +
                    "('" + email + "', '" + password + "', '" + nome + "', '" + null + "', '" + TipoUtenza.AMMINISTRATORE + "', '" + CE + "');";
            s.executeUpdate(q);
            String q2 = "SELECT * FROM `Utente` WHERE email = '" + email + "' AND password = '" + password + "'";
            ResultSet result = s.executeQuery(q2);
            if (result.next()) {
                System.out.println("ID: " + result.getInt("id"));
                System.out.println("Email: " + result.getString("email"));
                System.out.println("NomeUtente: " + result.getString("nomeUtente"));
                System.out.println("TipoUtenza: " + result.getString("tipoUtenza"));
                System.out.println("ImmagineProfilo: " + result.getString("immagineProfilo"));
                System.out.println("CE: " + result.getString("ce"));
            } else {
                System.out.println("Utente non trovato");
            }
        } catch (SQLException e) {
            throw new SQLException(e.getMessage());
        }
        System.out.println("Registrazione avvenuta con successo!");
    }

    public void LettoreRegistrazione() throws SQLException {

        String nomeUtente;
        do {
            System.out.println("Inserisci il tuo nome utente:");
            nomeUtente = Input.scr.nextLine().trim();
        } while (CheckNomeUtente(nomeUtente));

        String email;
        do {
            System.out.println("Inserisci la tua email:");
            email = Input.scr.nextLine().trim();
        } while (!checkEmail(email, true));

        String password;
        do {
            System.out.println("Ora imposta una password con almeno 5 caratteri");
            password = Input.scr.nextLine().trim();
        } while (!checkPassword("", password, true));

        try (Connection c = DriverManager.getConnection(URL, USER, PASSWORD)) {

            Statement s = c.createStatement();
            String q = "INSERT INTO `Utente` (email, password, nomeUtente, immagineProfilo, TipoUtenza, CE) VALUES" +
                    "('" + email + "', '" + password + "', '" + nomeUtente + "', '" + null + "', '" + TipoUtenza.LETTORE + "', '" + null + "');";
            s.executeUpdate(q);
            String q2 = "SELECT * FROM `Utente` WHERE email = '" + email + "' AND password = '" + password + "'";
            ResultSet result = s.executeQuery(q2);
            if (result.next()) {
                System.out.println("ID: " + result.getInt("id"));
                System.out.println("Email: " + result.getString("email"));
                System.out.println("NomeUtente: " + result.getString("nomeUtente"));
                System.out.println("TipoUtenza: " + result.getString("tipoUtenza"));
                System.out.println("ImmagineProfilo: " + result.getString("immagineProfilo"));
            } else {
                System.out.println("Utente non trovato");
            }
        } catch (SQLException e) {
            throw new SQLException(e.getMessage());
        }
        System.out.println("Registrazione avvenuta con successo!");
    }
}



