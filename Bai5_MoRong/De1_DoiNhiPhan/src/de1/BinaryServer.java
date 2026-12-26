package de1;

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

/**
 * De 1: TCP Server tuan tu — chi phuc vu 1 client tai 1 thoi diem.
 * Cac client khac ket noi trong luc server dang ban se doi den khi client
 * hien tai go "exit" hoac ngat ket noi. Server luon chay du tat ca client thoat.
 */
public class BinaryServer implements Closeable {

    public static final int DEFAULT_PORT = 5011;
    public static final String READY_SIGNAL = "READY";

    private final ServerSocket serverSocket;
    private volatile boolean dangChay = true;
    private volatile Socket clientHienTai;
    private Thread luongServer;

    public BinaryServer(int port) throws IOException {
        this.serverSocket = new ServerSocket();
        this.serverSocket.setReuseAddress(true);
        this.serverSocket.bind(new InetSocketAddress(port));
    }

    public int port() {
        return serverSocket.getLocalPort();
    }

    /** Chay server dong bo tren luong hien tai (dung trong main). */
    public void chay() {
        System.out.println("BinaryServer dang lang nghe tren cong " + port() + "...");
        vongLap();
    }

    /** Chay server tren luong nen (tien cho kiem thu tu dong). */
    public synchronized void batDauNen() {
        if (luongServer == null && dangChay) {
            luongServer = new Thread(this::vongLap, "BinaryServer-" + port());
            luongServer.setDaemon(true);
            luongServer.start();
        }
    }

    private void vongLap() {
        int demClient = 0;
        while (dangChay) {
            Socket client;
            try {
                // Chi goi accept() sau khi client truoc da ket thuc -> moi thoi diem 1 client.
                client = serverSocket.accept();
            } catch (IOException e) {
                break;
            }
            int ma = ++demClient;
            clientHienTai = client;
            System.out.println("Client #" + ma + " da ket noi: " + client.getRemoteSocketAddress());
            try (Socket s = client) {
                xuLyMotClient(s);
            } catch (IOException e) {
                // Client dong dot ngot: bo qua de server tiep tuc phuc vu client tiep theo.
            } finally {
                clientHienTai = null;
                System.out.println("Client #" + ma + " da ket thuc.");
            }
        }
    }

    private void xuLyMotClient(Socket socket) throws IOException {
        BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        PrintWriter out = new PrintWriter(
                new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);

        // Bao cho client biet da den luot phuc vu (client khac dang doi se chua nhan tin hieu nay).
        out.println(READY_SIGNAL);

        String dong;
        while (dangChay && (dong = in.readLine()) != null) {
            if (BinaryConverter.laLenhThoat(dong)) {
                break;
            }
            String ketQua = BinaryConverter.doiSangNhiPhan(dong);
            out.println(ketQua);
        }
    }

    @Override
    public void close() {
        dangChay = false;
        dongQuiet(serverSocket);
        dongQuiet(clientHienTai);
        if (luongServer != null && luongServer != Thread.currentThread()) {
            try {
                luongServer.join(2000);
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
        try (BinaryServer server = new BinaryServer(port)) {
            server.chay();
        } catch (IOException e) {
            System.err.println("Khong mo duoc cong " + port + ": " + e.getMessage());
        }
    }
}
