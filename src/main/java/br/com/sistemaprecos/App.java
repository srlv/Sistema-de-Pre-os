package br.com.sistemaprecos;

import br.com.sistemaprecos.database.DatabaseInitializer;
import br.com.sistemaprecos.view.Dashboard;

import javafx.application.Application;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) {

        DatabaseInitializer.inicializar();

        Dashboard dashboard =
                new Dashboard();

        dashboard.abrir();
    }

    public static void main(String[] args) {

        launch(args);
    }
}