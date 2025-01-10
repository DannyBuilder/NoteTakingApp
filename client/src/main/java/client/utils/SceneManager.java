package client.utils;

import client.utils.LocalizationManager;
import javafx.scene.Parent;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;

import java.util.ArrayList;
import java.util.List;

public class SceneManager {
    private static final List<Stage> stages = new ArrayList<>();

    public static void registerStage(Stage stage) {
        stages.add(stage);
    }

    public static void reloadAllScenes() {
        LocalizationManager localization = LocalizationManager.getInstance();
        for (Stage stage : stages) {
            try {
                FXMLLoader loader = new FXMLLoader(
                        SceneManager.class.getResource(stage.getUserData().toString()),
                        localization.getBundle()
                );
                Parent root = loader.load();
                stage.getScene().setRoot(root);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
