package thuchanh5;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;

/** Bai 5.3.4: quet mot khoang cong cua mot host va tra ve cac cong dang mo. */
public final class PortScanner {

    public static final int TIMEOUT_MAC_DINH_MS = 150;
    public static final int PORT_BAT_DAU_SACH = 1024;
    public static final int PORT_KET_THUC_SACH = 65535;

    private PortScanner() {
    }

    public static List<Integer> quet(String host, int tuPort, int denPort) throws IOException {
        return quet(host, tuPort, denPort, TIMEOUT_MAC_DINH_MS);
    }

    public static List<Integer> quet(String host, int tuPort, int denPort, int timeoutMs)
            throws IOException {
        return quetCoCallback(host, tuPort, denPort, timeoutMs, () -> false, null);
    }

    /** Quet khoang cong song song, goi callback ngay khi tim thay cong mo va ho tro huy. */
    public static List<Integer> quetCoCallback(String host, int tuPort, int denPort,
            int timeoutMs, BooleanSupplier daHuy, IntConsumer khiTimThay) throws IOException {
        if (host == null || host.trim().isEmpty()) {
            throw new UnknownHostException("Chưa nhập tên miền hoặc địa chỉ IP");
        }
        if (tuPort < 0 || denPort > 65535 || tuPort > denPort) {
            throw new IllegalArgumentException("Khoảng cổng không hợp lệ");
        }
        int timeout = Math.max(1, timeoutMs);
        InetAddress diaChi = InetAddress.getByName(host.trim());
        int soCong = denPort - tuPort + 1;
        int soLuong = Math.min(64, Math.max(1, soCong));
        Set<Integer> congMo = ConcurrentHashMap.newKeySet();
        BooleanSupplier kiemTraHuy = daHuy == null ? () -> false : daHuy;
        ExecutorService pool = Executors.newFixedThreadPool(soLuong, r -> {
            Thread t = new Thread(r, "PortScanner");
            t.setDaemon(true);
            return t;
        });
        try {
            List<Future<?>> viec = new ArrayList<>(soCong);
            for (int port = tuPort; port <= denPort; port++) {
                if (kiemTraHuy.getAsBoolean()) {
                    break;
                }
                int cong = port;
                viec.add(pool.submit(() -> {
                    if (kiemTraHuy.getAsBoolean()) {
                        return;
                    }
                    if (moDuoc(diaChi, cong, timeout)) {
                        congMo.add(cong);
                        if (khiTimThay != null) {
                            khiTimThay.accept(cong);
                        }
                    }
                }));
            }
            for (Future<?> f : viec) {
                if (kiemTraHuy.getAsBoolean()) {
                    f.cancel(true);
                    continue;
                }
                try {
                    f.get();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new IOException("Quet cong bi ngat");
                } catch (java.util.concurrent.CancellationException
                        | java.util.concurrent.ExecutionException e) {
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
