package udpchat;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.nio.charset.StandardCharsets;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/** Bai 6.2.3: khoi tao giao dien Chat va luong lang nghe goi tin UDP chat. */
public class Main {

    public static DatagramSocket moCongLangNghe(int congBatDau) throws Exception {
        for (int p = congBatDau; p < congBatDau + 100 && p <= 65535; p++) {
            try {
                return new DatagramSocket(p);
            } catch (Exception ignored) {
                // Cong da ban (vi du dang chay cua so thu 2 tren cung 1 may), thu cong ke tiep
            }
        }
        throw new Exception("Không mở được cổng lắng nghe UDP từ " + congBatDau);
    }

    public static void main(String[] args) {
        final DatagramSocket socket;
        try {
            socket = moCongLangNghe(Chat.PORT);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        final int listenPort = socket.getLocalPort();
        final Chat[] holder = new Chat[1];
        try {
            SwingUtilities.invokeAndWait(() -> {
                Chat app = new Chat();
                app.setTitle("Send (cổng " + listenPort + ")");
                app.addWindowListener(new WindowAdapter() {
                    @Override
                    public void windowClosing(WindowEvent e) {
                        socket.close();
                    }
                });
                app.setVisible(true);
                holder[0] = app;
            });
        } catch (Exception ex) {
            socket.close();
            JOptionPane.showMessageDialog(null, ex.toString(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Chat app = holder[0];

        // Doan nhan du lieu
        try {
            byte[] buffer = new byte[65507];
            boolean ktFinish = false;
            DatagramPacket receivePacket;
            String stReceive;
            while (!ktFinish && !socket.isClosed()) {
                receivePacket = new DatagramPacket(buffer, buffer.length);
                socket.receive(receivePacket);
                stReceive = new String(
                        receivePacket.getData(), receivePacket.getOffset(), receivePacket.getLength(),
                        StandardCharsets.UTF_8);
                final String line = "Nhận: " + stReceive;
                SwingUtilities.invokeLater(() -> {
                    String strContent = app.getContentChat();
                    if (strContent.isEmpty()) {
                        strContent = line;
                    } else {
                        strContent = strContent + "\n" + line;
                    }
                    app.setContentChat(strContent);
                });
                if (stReceive.trim().equals("end.")) {
                    ktFinish = true;
                }
            }
        } catch (Exception ex) {
            if (!socket.isClosed()) {
                SwingUtilities.invokeLater(() ->
                        JOptionPane.showMessageDialog(app, ex.toString(), "Lỗi", JOptionPane.ERROR_MESSAGE));
            }
        } finally {
            socket.close();
        }
    }
}
