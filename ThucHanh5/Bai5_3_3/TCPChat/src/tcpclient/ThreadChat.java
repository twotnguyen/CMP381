package tcpclient;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * Bai 5.3.3: luong lang nghe tin nhan TCP den (mac dinh cong 1234 nhu sach;
 * neu mo nhieu cua so tren cung 1 may se tu dong chon cong 1235, 1236...).
 */
public class ThreadChat implements Runnable {

    public static final int DEFAULT_PORT = 1234;

    private Scanner in = null;
    private Socket socket = null;
    public frmClient chat = null;
    ServerSocket server = null;
    private volatile boolean running = true;

    public ThreadChat() {
        this(DEFAULT_PORT, true);
    }

    public ThreadChat(int startPort, boolean autoFallback) {
        if (autoFallback) {
            for (int p = startPort; p < startPort + 20; p++) {
                try {
                    server = new ServerSocket(p);
                    break;
                } catch (IOException e) {
                    // Cong dang ban: thu cong ke tiep
                }
            }
            if (server == null) {
                try {
                    server = new ServerSocket(0);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        } else {
            try {
                server = new ServerSocket(startPort);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        Thread t = new Thread(this, "ThreadChat-" + getPort());
        t.setDaemon(true);
        t.start();
    }

    public int getPort() {
        return server == null ? -1 : server.getLocalPort();
    }

    public void close() {
        running = false;
        if (server != null) {
            try {
                server.close();
            } catch (IOException e) {
            }
        }
    }

    @Override
    public void run() {
        if (server == null) {
            return;
        }
        try {
            while (running) {
                socket = server.accept();
                try (Socket clientSocket = socket) {
                    this.in = new Scanner(clientSocket.getInputStream(), StandardCharsets.UTF_8);
                    while (this.in.hasNextLine()) {
                        String chuoi = this.in.nextLine().trim();
                        if (!chuoi.isEmpty() && chat != null) {
                            chat.Hienthi(chuoi + "\n");
                        }
                    }
                } catch (IOException e) {
                    // Client ngat ket noi: tiep tuc nhan ket noi khac
                }
            }
        } catch (Exception e) {
            // ServerSocket da dong
        }
    }
}
