package tcpserver;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/** Bai 5.3.2: luong phuc vu tung client TCP, tach chuoi so1@pheptoan@so2 va tinh ket qua. */
public class ServerThread implements Runnable {

    private Scanner in = null;
    private PrintWriter out = null;
    private Socket socket;
    private String name;

    public ServerThread(Socket socket, String name) throws IOException {
        this.socket = socket;
        this.name = name;
        this.in = new Scanner(this.socket.getInputStream(), StandardCharsets.UTF_8);
        this.out = new PrintWriter(
                new OutputStreamWriter(this.socket.getOutputStream(), StandardCharsets.UTF_8), true);
        new Thread(this).start();
    }

    @Override
    public void run() {
        try {
            while (in.hasNextLine()) {
                String chuoi = in.nextLine().trim();
                Scanner sc = new Scanner(chuoi);
                sc.useDelimiter("@");
                int so1 = sc.nextInt();
                String pheptoan = sc.next();
                int so2 = sc.nextInt();
                sc.close();
                if (pheptoan.equals("+")) {
                    out.println(so1 + so2);
                } else if (pheptoan.equals("-")) {
                    out.println(so1 - so2);
                } else if (pheptoan.equals("*")) {
                    out.println(so1 * so2);
                } else if (pheptoan.equals("/")) {
                    if (so2 == 0) {
                        out.println("Không thể chia cho 0");
                    } else {
                        out.println((float) so1 / so2);
                    }
                } else {
                    out.println("Phép toán không hợp lệ");
                }
            }
            System.out.println(name + " has departed");
        } catch (Exception e) {
            System.out.println(name + " has departed");
        } finally {
            try {
                socket.close();
            } catch (IOException e) {
            }
        }
    }
}
