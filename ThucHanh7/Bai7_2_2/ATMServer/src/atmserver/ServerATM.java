package atmserver;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.rmi.NoSuchObjectException;
import java.rmi.NotBoundException;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.RMIServerSocketFactory;
import java.rmi.server.UnicastRemoteObject;

/** Bai 7.2.2: khoi tao RMI Registry (mac dinh cong 3457) va dang ky dich vu "rmiATM". */
public class ServerATM {

    public static final int DEFAULT_PORT = 3457;
    public static final String SERVICE_NAME = "rmiATM";

    public static final class ServerHandle implements AutoCloseable {
        private final Registry registry;
        private final QuanLyATM atm;
        private final int port;
        private final String host;

        private ServerHandle(Registry registry, QuanLyATM atm, int port, String host) {
            this.registry = registry;
            this.atm = atm;
            this.port = port;
            this.host = host;
        }

        public int getPort() {
            return port;
        }

        public String getHost() {
            return host;
        }

        @Override
        public void close() {
            try {
                registry.unbind(SERVICE_NAME);
            } catch (RemoteException | NotBoundException ignored) {
            }
            unexportQuietly(atm);
            unexportQuietly(registry);
        }

        private static void unexportQuietly(Remote obj) {
            try {
                UnicastRemoteObject.unexportObject(obj, true);
            } catch (NoSuchObjectException ignored) {
            }
        }
    }

    private static final class SharedPortFactory implements RMIServerSocketFactory {
        private final InetAddress bindAddr;
        private int actualPort;

        private SharedPortFactory(InetAddress bindAddr) {
            this.bindAddr = bindAddr;
        }

        @Override
        public ServerSocket createServerSocket(int requestedPort) throws IOException {
            ServerSocket ss = new ServerSocket(requestedPort, 0, bindAddr);
            actualPort = ss.getLocalPort();
            return ss;
        }
    }

    public static ServerHandle startServer(int port) throws IOException {
        if (port < 0 || port > 65535) {
            throw new IllegalArgumentException("Cổng phải nằm trong khoảng 0..65535!");
        }
        String host = System.getProperty("java.rmi.server.hostname");
        if (host == null || host.isBlank()) {
            host = "127.0.0.1";
            System.setProperty("java.rmi.server.hostname", host);
        }
        SharedPortFactory factory = new SharedPortFactory(InetAddress.getByName(host));
        Registry registry = LocateRegistry.createRegistry(port, null, factory);
        QuanLyATM atm = null;
        try {
            atm = new QuanLyATM(port, null, factory);
            registry.rebind(SERVICE_NAME, atm);
            return new ServerHandle(registry, atm, factory.actualPort, host);
        } catch (RemoteException | RuntimeException ex) {
            if (atm != null) {
                try {
                    UnicastRemoteObject.unexportObject(atm, true);
                } catch (NoSuchObjectException ignored) {
                }
            }
            try {
                UnicastRemoteObject.unexportObject(registry, true);
            } catch (NoSuchObjectException ignored) {
            }
            throw ex;
        }
    }

    public static void main(String[] args) {
        int port = DEFAULT_PORT;
        if (args.length >= 1) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.err.println("Cong khong hop le: " + args[0]);
                return;
            }
        }
        try {
            ServerHandle handle = startServer(port);
            Runtime.getRuntime().addShutdownHook(new Thread(handle::close, "rmi-atm-shutdown"));
            System.out.println("ATM RMI Server dang lang nghe tai " + handle.getHost() + ":"
                    + handle.getPort() + " (ten dich vu: " + SERVICE_NAME + ")");
        } catch (Exception ex) {
            System.out.println(ex);
        }
    }
}
