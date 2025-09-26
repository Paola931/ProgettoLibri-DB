import java.sql.SQLException;

public class Menu {

    LoginRegistrazione logReg = new LoginRegistrazione();
    Amministratore amministratore = new Amministratore();
    Lettore lettore = new Lettore();
    public Menu() {
    }

    //MENU PRINCIPALE

    public void menuPrincipale() throws Exception {
        int scelta;
        do {
            System.out.println("Benvenuto! Premi:");
            System.out.println("1 - Registrati");
            System.out.println("2 - Accedi");
            System.out.println("0 - Esci");

            while (true) {
                try {
                    scelta = Integer.parseInt(Input.scr.nextLine().trim());
                    break;
                } catch (NumberFormatException e) {
                    System.out.println("Inserisci un numero valido (0, 1 o 2)");
                }
            }

            switch (scelta) {
                case 0:
                    System.out.println("Stai uscendo, arrivederci!");
                    break;
                case 1:
                    logReg.Registrazione();
                    break;
                case 2:
                    Utente utenteCorrente = logReg.Login();
                    if (utenteCorrente != null) {
                        if (utenteCorrente.getTipoUtenza() == TipoUtenza.AMMINISTRATORE) {
                            menuAmminisratore(utenteCorrente);
                        } else if (utenteCorrente.getTipoUtenza() == TipoUtenza.LETTORE) {
                            menuLettore(utenteCorrente);
                        }
                    } else {
                        System.out.println("Login fallito. Riprova.");
                    }
                    break;
                default:
                    System.out.println("Puoi scegliere solo tra tre opzioni");
                    break;
            }
        } while (scelta != 0);
    }

    private boolean checkSceltaAdmin(int nScelta){
        if((nScelta < 1) || (nScelta > 7)){
            System.out.println("Scegli una tra le 7 funzionalità");
        }
            return false;
    }

    //MENU AMMINISTRATORE

    public void menuAmminisratore(Utente utenteCorrente) throws SQLException {
        int sceltaMenu;
        do {
            System.out.println("Scegli un numero per accedere alla diverse funzionalità:");
            System.out.println("1 Aggiungi un libro al catalogo");
            System.out.println("2 Elimina un libro dal catalogo");
            System.out.println("3 Modifica la tua email");
            System.out.println("4 Modifica la tua password");
            System.out.println("5 Modifica l'immagine del profilo");
            System.out.println("6 Cerca un libro");
            System.out.println("7 LogOut");

            do {
                sceltaMenu = Input.scr.nextInt();
                Input.scr.nextLine();
            } while (checkSceltaAdmin(sceltaMenu));

            switch (sceltaMenu) {
                case 1:
                    amministratore.aggiungiLibroCatalogo(utenteCorrente);
                    break;
                case 2:
                    amministratore.eliminaLibro();
                    break;
                case 3:
                    utenteCorrente.modificaEmail(utenteCorrente);
                    break;
                case 4:
                    utenteCorrente.modificaPassword(utenteCorrente);
                    break;
                case 5:
                    utenteCorrente.modificaImmagineProfilo(utenteCorrente);
                    break;
                case 6:
                    utenteCorrente.cercaLibro();
                    break;
                default:
                    System.out.println("Arrivederci");
                    break;
            }
        }while(sceltaMenu != 7);
    }

    private boolean checkSceltaLettore(int sceltaL){
        if((sceltaL < 1) || (sceltaL > 10)){
            System.out.println("Scegli una tra le 10 funzionalità");
        }
        return false;
    }

    //MENU LETTORE

    public void menuLettore(Utente utenteCorrente) throws Exception {
        int scelta;

       do {
           System.out.println("Scegli un numero per accedere alla diverse funzionalità:");
           System.out.println("1 Cerca un libro");
           System.out.println("2 Aggiungi un libro alla lista dei libri letti");
           System.out.println("3 Aggiungi un libro alla tua lista desideri");
           System.out.println("4 Visualizza i libri già letti");
           System.out.println("5 Visualizza la lista desideri");
           System.out.println("6 Modifica email");
           System.out.println("7 Modifica password");
           System.out.println("8 Modifica immagine del profilo");
           System.out.println("9 Modifica nome utente");
           System.out.println("10 LogOut");

           do {
               scelta = Input.scr.nextInt();
               Input.scr.nextLine();
           } while (checkSceltaLettore(scelta));

           switch (scelta) {
               case 1:
                  utenteCorrente.cercaLibro();
                   break;
               case 2:
                   lettore.AggiungiLibriLetti(utenteCorrente);
                   break;
               case 3:
                   lettore.AggiungiListaDesideri(utenteCorrente);
                   break;
               case 4:
                   lettore.visioneLibriLetti(utenteCorrente);
                   break;
               case 5:
                   lettore.visioneListaDesideri(utenteCorrente);
                   break;
               case 6:
                   utenteCorrente.modificaEmail(utenteCorrente);
                   break;
               case 7:
                   utenteCorrente.modificaPassword(utenteCorrente);
                   break;
               case 8:
                   utenteCorrente.modificaImmagineProfilo(utenteCorrente);
                   break;
               case 9:
                   utenteCorrente.modificaNomeUtente(utenteCorrente);
                   break;
               default:
                   System.out.println("Arrivederci");
                   break;
           }
       }while(scelta != 10);
    }

}
