package de2;

import java.io.BufferedReader;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * De 2: TCP Server nhan cau lenh "LIST <ten thu muc>" tu Client va gui tra
 * danh sach cac tap tin, thu muc con (dong dau la so dong phan hoi).
 */
public class ListServer implements Closeable {

    public static final int DEFAULT_PORT = 5012;

    private final ServerSocket serverSocket;
    private final ExecutorService pool;
    private final Set<Socket> cacClient = ConcurrentHashMap.newKeySet();
    private volatile boolean dangChay = true;
    private Thread luongChapNhan;

    public ListServer(int port) throws IOException {
        this.serverSocket = new ServerSocket();
        this.serverSocket.setReuseAddress(true);
        this.serverSocket.bind(new InetSocketAddress(port));
        this.pool = Executors.newCachedThreadPool(r -> {  // Khởi tạo "hồ chứa luồng" (Thread Pool) — trong Constructor
            Thread t = new Thread(r, "ListServer-client");
            t.setDaemon(true);
            return t;
        });
    }

    public int port() {
        return serverSocket.getLocalPort();
    }

    public void chay() {
        System.out.println("ListServer dang lang nghe tren cong " + port() + "...");
        vongLap();
    }

    public synchronized void batDauNen() {
        if (luongChapNhan == null && dangChay) {
            luongChapNhan = new Thread(this::vongLap, "ListServer-" + port());
            luongChapNhan.setDaemon(true);
            luongChapNhan.start();
        }
    }

    private void vongLap() {
        while (dangChay) {
            Socket client;
            try {
                client = serverSocket.accept();
            } catch (IOException e) {
                break;
            }
            cacClient.add(client);
            pool.execute(() -> xuLyClient(client)); // xu ly da luong
        }
    }
    // chay song song tren moi luong
    private void xuLyClient(Socket client) {
        try (Socket s = client) {
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter out = new PrintWriter(
                    new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8), true);
            String cauLenh;
            while (dangChay && (cauLenh = in.readLine()) != null) {
                if (DirectoryLister.laLenhThoat(cauLenh)) {
                    break;
                }
                List<String> ketQua = DirectoryLister.xuLyLenh(cauLenh);
                out.println(ketQua.size()); // Dòng đầu tiên luôn là số lượng dòng sắp gửi
                for (String dong : ketQua) { 
                    out.println(dong); // Gửi đúng số dòng đó
                }
            }
        } catch (IOException e) {
            // Client ngat ket noi: bo qua
        } finally {
            cacClient.remove(client);
        }
    }

    @Override
    public void close() {
        dangChay = false;
        dongQuiet(serverSocket);
        for (Socket s : cacClient) {
            dongQuiet(s);
        }
        pool.shutdownNow();
        try {
            pool.awaitTermination(2, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        if (luongChapNhan != null && luongChapNhan != Thread.currentThread()) {
            try {
                luongChapNhan.join(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private static void dongQuiet(Closeable c) {
        if (c != null) {
            try {
                c.close();
            } catch (IOException e) {
            }
        }
    }

    public static void main(String[] args) {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : DEFAULT_PORT;
        try (ListServer server = new ListServer(port)) {
            server.chay();
        } catch (IOException e) {
            System.err.println("Khong mo duoc cong " + port + ": " + e.getMessage());
        }
    }
}
