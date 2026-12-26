package tcpportscanner;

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

/** Bai 5.3.4: quet song song cac cong hoat dong (1024..65535) cua mot may chu. */
public final class PortScanner {

    public static final int PORT_BAT_DAU = 1024;
    public static final int PORT_KET_THUC = 65535;

    private PortScanner() {
    }

    public static List<Integer> quet(String host, int tuPort, int denPort,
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
                    try (Socket s = new Socket()) {
                        s.connect(new InetSocketAddress(diaChi, cong), timeout);
                        congMo.add(cong);
                        if (khiTimThay != null) {
                            khiTimThay.accept(cong);
                        }
                    } catch (IOException e) {
                        // Cong dong hoac timeout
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
                    throw new IOException("Quét cổng bị ngắt");
                } catch (Exception e) {
                    // Bo qua loi rieng cua tung cong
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
}
