import controller.ClientController;
import java.sql.Connection;   // <-- la bonne importation
import model.DB;
import view.Accueil;
import view.Article;

public class Pressing {
    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> {
            Article view = new Article();   
            DB db = new DB();
            Connection conn = db.Getconnection(); 
//            ClientController controller = new ClientController(view, conn); 
            Accueil accueil = new Accueil();
            accueil.setVisible(true);
        });
    }
}
