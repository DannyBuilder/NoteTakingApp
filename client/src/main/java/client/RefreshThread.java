package client;


import commons.Note;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.time.LocalTime;

public class RefreshThread {

    private UiUtilities uiUtilities;
    private SearchUtilities searchUtilities;
    private Thread thread;

    /**
     * This is a constructor for the Thread. It takes a Note Controller
     * @param uiUtilities the UiUtilities needed for running this
     * @param searchUtilities the SearchUtilities class
     */
    public RefreshThread(UiUtilities uiUtilities, SearchUtilities searchUtilities) {
        this.uiUtilities = uiUtilities;
        this.searchUtilities = searchUtilities;
    }

    private final Runnable task = () -> {
        while (true) { // Infinite loop to keep the thread running

            try {
                // Sleep for 5 seconds (5000 milliseconds)
                Thread.sleep(5000);
            } catch (InterruptedException e) {
                System.out.println("Thread interrupted, stopping...");
                Thread.currentThread().interrupt(); // Restore the interrupt status
                break; // Exit the loop if thread is interrupted
            }
            System.out.println("Task executed at: " + LocalTime.now());
            uiUtilities.setNotes(searchUtilities.getAllNotes());
        }
    };

    /**
     * This method starts the thread
     */
    public void startThread() {
        thread = Thread.ofVirtual().start(task);
        System.out.println("Starting thread");
    }

    /**
     * This method stops the thread if it is running
     */
    public void stopThread() {
        if (thread != null && thread.isAlive()) {
            thread.interrupt(); // Interrupt the thread
            System.out.println("Thread interrupt called.");
        }
    }
}
