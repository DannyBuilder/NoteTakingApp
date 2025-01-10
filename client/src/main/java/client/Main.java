package client;

import static com.google.inject.Guice.createInjector;

import java.io.IOException;
import java.net.URISyntaxException;

import com.google.inject.Injector;

import client.scenes.MainCtrl;
import client.utils.ServerUtils;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.stage.Stage;
import client.RefreshThread;

public class Main extends Application {

	private static final Injector INJECTOR = createInjector(new MyModule());
	private static final MyFXML FXML = new MyFXML(INJECTOR);
	private RefreshThread refreshThread;

	public static void main(String[] args) throws URISyntaxException, IOException {
		launch();
	}

	@Override
	public void start(Stage primaryStage) throws Exception {

		var serverUtils = INJECTOR.getInstance(ServerUtils.class);
		if (!serverUtils.isServerAvailable()) {
			var msg = "Server needs to be started before the client, but it does not seem to be available. Shutting down.";
			System.err.println(msg);
			return;
		}

		var note = FXML.load(NoteController.class, "client", "scenes", "note.fxml");

		var mainCtrl = INJECTOR.getInstance(MainCtrl.class);
		mainCtrl.initialize(primaryStage, note);

		FXMLLoader loader = new FXMLLoader(getClass().getResource("scenes/note.fxml"));
		Parent root = loader.load();  // Load the FXML file
		NoteController noteController = loader.getController();

		//RefreshThread refreshThread = new RefreshThread(noteController);

		primaryStage.setOnCloseRequest(event -> {
			System.out.println("Window is closing...");
			//refreshThread.stopThread();
		});


	}
}
