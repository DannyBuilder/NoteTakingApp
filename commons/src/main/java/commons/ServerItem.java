package commons;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;
import org.springframework.web.client.RestTemplate;

public class ServerItem {

    private String port;
    private String name;
    private boolean accessible;

    public static RestTemplate restTemplate = new RestTemplate();

    public ServerItem(String port, String name, boolean accessible) {
        this.port = port;
        this.name = name;
        this.accessible = accessible;
    }
    public String getPort() {
        return port;
    }
    public void setPort(String port) {
        this.port = port;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public boolean isAccessible() {
        return accessible;
    }
    public void setAccessible(boolean accessible) {
        this.accessible = accessible;
    }
}
