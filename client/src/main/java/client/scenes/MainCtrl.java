package client.scenes;

import client.MainController;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Pair;

public class MainCtrl {

    private Stage primaryStage;
    private MainController mainController;
    private Scene overview;
    private AddQuoteCtrl addCtrl;
    private Scene add;

    public void initialize(Stage primaryStage, Pair<MainController, Parent> overview) {
        this.primaryStage = primaryStage;
        this.mainController = overview.getKey();
        this.overview = new Scene(overview.getValue());

        mainController.refreshNotes();
        mainController.getSelectedNote();
        showOverview();
        primaryStage.show();
    }
    public void showOverview() {
        primaryStage.setTitle("Quotes: Overview");
        primaryStage.setScene(overview);
    }

    public void showAdd() {
        primaryStage.setTitle("Quotes: Adding Quote");
        primaryStage.setScene(add);
        add.setOnKeyPressed(e -> addCtrl.keyPressed(e));
    }
}
