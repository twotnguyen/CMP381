package udpftpserver;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;

/** Bai 6.3.1: diem khoi chay UDPFTPServer (mac dinh cong 10001, thu muc ~/cmp381-udp-ftp). */
public class Main {

    public static void main(String[] args) {
        Path rootDir = args.length >= 1
                ? Paths.get(args[0])
                : Paths.get(System.getProperty("user.home"), "cmp381-udp-ftp");
        int port = UDPFTPServer.DEFAULT_PORT;
        if (args.length >= 2) {
            try {
                port = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                System.err.println("Cong khong hop le: " + args[1]);
                return;
            }
        }
        try {
            Files.createDirectories(rootDir);
            Path mau = rootDir.resolve("hello.txt");
            if (!Files.exists(mau)) {
                Files.writeString(mau,
                        "Xin chào từ UDPFTPServer (Bài 6.3.1 - CMP381)!\n",
                        StandardCharsets.UTF_8);
            }
            try (UDPFTPServer server = new UDPFTPServer(rootDir, port)) {
                System.out.println("UDPFTPServer dang lang nghe cong " + server.getLocalPort());
                System.out.println("Thu muc goc: " + rootDir.toAbsolutePath());
                server.action();
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Khong the khoi dong UDPFTPServer tren cong " + port);
        }
    }
}
