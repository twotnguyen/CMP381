package thuchanh5;

import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.function.Consumer;

/** Bai 5.3.3: mot peer chat, nhan tin tren luong rieng va gui tin qua TCP. */
public class ChatPeer implements Closeable {

    private final String nick;
    private final Consumer<String> khiNhan;
    private volatile ServerSocket serverSocket;
    private volatile Socket socket;
    private volatile PrintWriter out;
    private volatile boolean daDong;
    private Thread luongChapNhan;
    private Thread luongNhan;

    public ChatPeer(String nick, Consumer<String> khiNhan) {
        this.nick = Objects.requireNonNull(nick, "nick");
        this.khiNhan = Objects.requireNonNull(khiNhan, "khiNhan");
    }

    public String nick() {
        return nick;
    }

    /** Mo cong cho peer khac ket noi; khong chan luong goi. */
    public synchronized void langNghe(int port) throws IOException {
        if (daDong || socket != null || serverSocket != null) {
            throw new IllegalStateException("Khong the mo phien chat moi");
        }
        ServerSocket server = new ServerSocket(port);
        serverSocket = server;
        luongChapNhan = new Thread(() -> {
            try {
                Socket moi = server.accept();
                try {
                    datSocket(moi);
                } catch (IOException e) {
                    MultiThreadServer.dongQuiet(moi);
                }
            } catch (IOException e) {
                // Server bi dong: ket thuc luong chap nhan.
            }
        }, "ChatPeer-accept-" + nick);
        luongChapNhan.setDaemon(true);
        luongChapNhan.start();
    }

    public int port() {
        ServerSocket server = serverSocket;
        return server == null ? -1 : server.getLocalPort();
    }

    /** Ket noi toi peer dang lang nghe. */
    public synchronized void ketNoi(String host, int port) throws IOException {
        if (daDong || socket != null || serverSocket != null) {
            throw new IllegalStateException("Khong the mo phien chat moi");
        }
        Socket moi = new Socket();
        try {
            moi.connect(new InetSocketAddress(host, port), 3000);
            datSocket(moi);
        } catch (IOException | IllegalArgumentException e) {
            MultiThreadServer.dongQuiet(moi);
            throw e;
        }
    }

    private synchronized void datSocket(Socket moi) throws IOException {
        if (daDong) {
            moi.close();
            return;
        }
        out = new PrintWriter(new OutputStreamWriter(moi.getOutputStream(),
                StandardCharsets.UTF_8), false);
        socket = moi;
        luongNhan = new Thread(this::vongNhan, "ChatPeer-nhan-" + nick);
        luongNhan.setDaemon(true);
        luongNhan.start();
    }

    private void vongNhan() {
        Socket ketNoi = socket;
        if (ketNoi == null) {
            return;
        }
        try {
            InputStream in = ketNoi.getInputStream();
            String dong;
            while (!daDong && (dong = SocketIO.docDong(in)) != null) {
                try {
                    khiNhan.accept(dong);
                } catch (RuntimeException e) {
                    // Loi o xu ly hien thi khong duoc lam chet luong nhan.
                }
            }
        } catch (IOException e) {
            // Ket noi bi dong: ket thuc luong nhan.
        } finally {
            MultiThreadServer.dongQuiet(ketNoi);
        }
    }

    public boolean daKetNoi() {
        Socket ketNoi = socket;
        return ketNoi != null && !ketNoi.isClosed() && out != null;
    }

    public synchronized void gui(String tin) {
        if (!daKetNoi()) {
            throw new IllegalStateException("Chua ket noi");
        }
        out.print(nick + ": " + tin + "\n");
        if (out.checkError()) {
            MultiThreadServer.dongQuiet(socket);
            throw new IllegalStateException("Chua ket noi");
        }
    }

    public void dong() {
        synchronized (this) {
            if (daDong) {
                return;
            }
            daDong = true;
            MultiThreadServer.dongQuiet(serverSocket);
            serverSocket = null;
            MultiThreadServer.dongQuiet(socket);
            socket = null;
            out = null;
        }
        join(luongChapNhan);
        join(luongNhan);
    }

    private static void join(Thread t) {
        if (t != null && t != Thread.currentThread()) {
            try {
                t.join(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    @Override
    public void close() {
        dong();
    }
}
