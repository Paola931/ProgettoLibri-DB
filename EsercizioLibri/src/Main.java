import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Main {
    public static void main(String[] args) throws Exception {

        Menu menu = new Menu();
        final String URL = "jdbc:mysql://localhost:3307/new_schema?useSSL=false&serverTimezone=UTC";
        final String USER = "root";
        final String PASSWORD = "password";

        menu.menuPrincipale();
    }




}

