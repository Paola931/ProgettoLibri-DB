import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

public class UpDownload {

    private BufferedImage foto;

    public UpDownload(BufferedImage foto) {
        this.foto = foto;
    }

    public UpDownload() {
    }

    public boolean caricaFoto(String path) {
        try {
            foto = ImageIO.read(new File(path));
            System.out.println("Foto caricata correttamente!");
            return false;
        } catch (Exception e) {
            System.out.println("Errore nel caricamento della foto: " + e.getMessage());
            return true;
        }
    }

    public String mostraFoto(String path) {
        try {
            BufferedImage foto = ImageIO.read(new File(path));

            JFrame frame = new JFrame("Foto");
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // meglio che EXIT_ON_CLOSE
            frame.setSize(foto.getWidth(), foto.getHeight());

            JLabel label = new JLabel(new ImageIcon(foto));
            frame.add(label);
            frame.pack(); // adatta la finestra alle dimensioni dell’immagine
            frame.setVisible(true);

            System.out.println("Foto caricata e mostrata correttamente!");
        } catch (Exception e) {
            System.out.println("Errore nel caricamento della foto: " + e.getMessage());
        }
        return "!";
    }
}
