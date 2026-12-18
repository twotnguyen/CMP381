package thuchanh5;

import java.io.Closeable;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/** Server TCP da luong: moi client duoc xu ly tren mot luong rieng. */
abstract class MultiThreadServer implements Closeable {

    private final ServerSocket serverSocket;
    private final ExecutorService pool;
    private final Set<Socket> cacClient = ConcurrentHashMap.newKeySet();
    private volatile boolean dangChay = true;
    private Thread luongChapNhan;

    protected MultiThreadServer(int port) throws IOException {
        serverSocket = new ServerSocket();
        serverSocket.setReuseAddress(true);
        serverSocket.bind(new InetSocketAddress(port));
        pool = Executors.newCachedThreadPool(r -> {
            Thread t = new Thread(r, "TcpServer-client");
            t.setDaemon(true);
            return t;
        });
    }

    public int port() {
        return serverSocket.getLocalPort();
    }

    public synchronized void batDau() {
        if (dangChay && luongChapNhan == null) {
            luongChapNhan = new Thread(this::vongLap, "TcpServer-" + port());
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
            pool.execute(() -> xuLyAnToan(client));
        }
    }

    private void xuLyAnToan(Socket client) {
        try {
            xuLy(client);
        } catch (IOException e) {
            // Client dong dot ngot: bo qua, server tiep tuc phuc vu.
        } finally {
            dongQuiet(client);
            cacClient.remove(client);
        }
    }

    protected abstract void xuLy(Socket client) throws IOException;

    public synchronized void dong() {
        dangChay = false;
        dongQuiet(serverSocket);
        if (luongChapNhan != null) {
            try {
                luongChapNhan.join(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        for (Socket client : cacClient) {
            dongQuiet(client);
        }
        pool.shutdownNow();
        try {
            pool.awaitTermination(2, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Override
    public void close() {
        dong();
    }

    static void dongQuiet(Closeable c) {
        if (c != null) {
            try {
                c.close();
            } catch (IOException e) {
                // Bo qua khi don dep.
            }
        }
    }
}
