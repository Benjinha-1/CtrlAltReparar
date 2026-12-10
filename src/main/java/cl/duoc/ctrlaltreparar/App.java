package cl.duoc.ctrlaltreparar;

import cl.duoc.ctrlaltreparar.controller.MainController;
import cl.duoc.ctrlaltreparar.dao.ProductoDAOImpl;
import cl.duoc.ctrlaltreparar.repository.InventarioRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/main-view.fxml"));
        InventarioRepository repository = new InventarioRepository(new ProductoDAOImpl());
        loader.setControllerFactory(tipo -> new MainController(repository));
        stage.setScene(new Scene(loader.load()));
        stage.setTitle("CtrlAlt Reparar — Inventario de repuestos");
        stage.show();
    }
}
