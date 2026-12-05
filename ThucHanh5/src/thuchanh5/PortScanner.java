package thuchanh5;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/** Bai 5.3.4: quet mot khoang cong cua mot host va tra ve cac cong dang mo. */
public final class PortScanner {

    public static final int TIMEOUT_MAC_DINH_MS = 150;

    private PortScanner() {
    }

    public static List<Integer> quet(String host, int tuPort, int denPort) throws IOException {
        return quet(host, tuPort, denPort, TIMEOUT_MAC_DINH_MS);
    }

    public static List<Integer> quet(String host, int tuPort, int denPort, int timeoutMs)
            throws IOException {
        if (tuPort < 0 || denPort > 65535 || tuPort > denPort) {
            throw new IllegalArgumentException("Khoang cong khong hop le");
        }
        int timeout = Math.max(1, timeoutMs);
        InetAddress diaChi = InetAddress.getByName(host);
        int soCong = denPort - tuPort + 1;
        int soLuong = Math.min(64, Math.max(1, soCong));
        Set<Integer> congMo = ConcurrentHashMap.newKeySet();
        ExecutorService pool = Executors.newFixedThreadPool(soLuong, r -> {
            Thread t = new Thread(r, "PortScanner");
            t.setDaemon(true);
            return t;
        });
        try {
            List<Future<?>> viec = new ArrayList<>(soCong);
            for (int port = tuPort; port <= denPort; port++) {
                int cong = port;
                viec.add(pool.submit(() -> {
                    if (moDuoc(diaChi, cong, timeout)) {
                        congMo.add(cong);
                    }
                }));
            }
            for (Future<?> f : viec) {
                try {
                    f.get();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new IOException("Quet cong bi ngat");
                } catch (java.util.concurrent.ExecutionException e) {
                    // Loi rieng cua mot cong khong lam hong ca lan quet.
                }
            }
        } finally {
            pool.shutdownNow();
            try {
                pool.awaitTermination(2, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        return congMo.stream().sorted().toList();
    }

    private static boolean moDuoc(InetAddress diaChi, int port, int timeoutMs) {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(diaChi, port), timeoutMs);
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
