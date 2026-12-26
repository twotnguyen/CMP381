package tcpserver;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/** Bai 5.3.1: luong phuc vu tung client TCP, chuyen chuoi thanh chu in hoa. */
public class ServerThread implements Runnable {

    private Scanner in = null;
    private PrintWriter out = null;
    private Socket socket;
    private String name;

    public ServerThread(Socket socket, String name) throws IOException {
        this.socket = socket;
        this.name = name;
        this.in = new Scanner(this.socket.getInputStream(), StandardCharsets.UTF_8);
        this.out = new PrintWriter(
                new OutputStreamWriter(this.socket.getOutputStream(), StandardCharsets.UTF_8), true);
        new Thread(this).start();
    }

    @Override
    public void run() {
        try {
            while (in.hasNextLine()) {
                String chuoi = in.nextLine().trim();
                chuoi = chuoi.toUpperCase();
                out.println(chuoi);
            }
            System.out.println(name + " has departed");
        } catch (Exception e) {
            System.out.println(name + " has departed");
        } finally {
            try {
                socket.close();
            } catch (IOException e) {
            }
        }
    }
}
