package multicastmessage;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.MulticastSocket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

/** Bai 6.3.2: gia nhap nhom multicast, gui thong diep va nhan cac thong diep gui toi nhom. */
public class MulticastHelper implements AutoCloseable {

    public static final String DEFAULT_GROUP = "239.0.0.36";
    public static final int DEFAULT_PORT = 1237;
    private static final int TTL = 1;

    private final InetAddress group;
    private final int port;
    private final MulticastSocket socket;
    private volatile boolean running;
    private Thread recvThread;
    private boolean closed;

    public MulticastHelper(String groupAddress, int port) throws IOException {
        if (groupAddress == null || groupAddress.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập địa chỉ Multicast!");
        }
        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("Cổng phải nằm trong khoảng 1..65535!");
        }
        InetAddress addr = InetAddress.getByName(groupAddress.trim());
        if (!addr.isMulticastAddress()) {
            throw new IllegalArgumentException("Địa chỉ không phải Multicast: " + groupAddress);
        }
        MulticastSocket s = new MulticastSocket(port);
        try {
            s.setTimeToLive(TTL);
            s.joinGroup(new InetSocketAddress(addr, port), null);
            s.setSoTimeout(200);
        } catch (IOException | RuntimeException e) {
            s.close();
            throw e;
        }
        this.group = addr;
        this.port = port;
        this.socket = s;
    }

    public int getPort() {
        return port;
    }

    public String getGroupHostAddress() {
        return group.getHostAddress();
    }

    public synchronized void startReceiving(Consumer<String> onMessage) {
        if (recvThread != null || closed) {
            return;
        }
        running = true;
        recvThread = new Thread(() -> {
            byte[] buf = new byte[65507];
            while (running && !socket.isClosed()) {
                DatagramPacket pkt = new DatagramPacket(buf, buf.length);
                try {
                    socket.receive(pkt);
                } catch (SocketTimeoutException e) {
                    continue;
                } catch (IOException e) {
                    break;
                }
                String msg = new String(pkt.getData(), pkt.getOffset(), pkt.getLength(),
                        StandardCharsets.UTF_8);
                String source = pkt.getAddress().getHostAddress() + ":" + pkt.getPort();
                onMessage.accept("[" + source + "] " + msg);
            }
        }, "multicast-msg-recv-" + port);
        recvThread.setDaemon(true);
        recvThread.start();
    }

    public void sendMessage(String message) throws IOException {
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập thông điệp cần gửi!");
        }
        byte[] data = message.getBytes(StandardCharsets.UTF_8);
        socket.send(new DatagramPacket(data, data.length, group, port));
    }

    @Override
    public synchronized void close() {
        if (closed) {
            return;
        }
        closed = true;
        running = false;
        try {
            socket.leaveGroup(new InetSocketAddress(group, port), null);
        } catch (IOException ignored) {
        }
        socket.close();
        if (recvThread != null && recvThread != Thread.currentThread()) {
            try {
                recvThread.join(1500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            recvThread = null;
        }
    }
}
