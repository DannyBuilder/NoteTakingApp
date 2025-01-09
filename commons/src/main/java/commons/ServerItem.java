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

    /**
     * This method will read all servers from servers.txt file and create ArrayList of
     * ServerItems from them. If you added a new server configuration then please add it also to the servers.txt file
     * in the format of
     * SERVER_NAME PORT
     * The method will also send a health request to all the specified servers to see which of them are available,
     * so see their status.
     * @return the ArrayList of ServerItems that are read from the servers.txt file
     */
    public static ArrayList<ServerItem> readServerItems() {
        ArrayList<ServerItem> items = new ArrayList<ServerItem>();
        try {
            Scanner sc = new Scanner(new File("commons/servers.txt"));
            while (sc.hasNextLine()) {
                String line = sc.nextLine();
                String[] parts = line.split(" ");

                String port = parts[1];
                String database = "http://localhost:"+port+"/notes/healthCheck";
                boolean checked;
                try{
                    checked = Boolean.TRUE.equals(restTemplate.getForObject(database, Boolean.class));
                }catch(Exception e){
                    checked = false;
                }
                ServerItem item = new ServerItem(parts[1], parts[0], checked);
                String info = "not active";
                if(checked) {
                    info = "Active";
                }
                System.out.println(parts[1] + "   " + info + "  " + parts[0]);
                items.add(item);
            }
        } catch (FileNotFoundException e) {
            System.out.println("File not found");
        }

        return items;
    }

    public static boolean isThisServerOnline(String port){
        String database = "http://localhost:"+port+"/notes/healthCheck";
        boolean checked;
        try{
            checked = Boolean.TRUE.equals(restTemplate.getForObject(database, Boolean.class));
        }catch(Exception e){
            checked = false;
        }
        return checked;
    }
}
