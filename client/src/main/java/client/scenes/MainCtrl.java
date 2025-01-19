package client.scenes;

import client.Variables;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Pair;

public class MainCtrl {

    private Stage primaryStage;
    private Variables var;
    private Scene overview;
    private AddQuoteCtrl addCtrl;
    private Scene add;

    public void initialize(Stage primaryStage, Pair<Variables, Parent> overview) {
        this.primaryStage = primaryStage;
        this.var = overview.getKey();
        this.overview = new Scene(overview.getValue());
        this.overview.getStylesheets().add(var.getCurrentMode());

        //var.refreshNotes();
        //var.getSelectedNote();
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
