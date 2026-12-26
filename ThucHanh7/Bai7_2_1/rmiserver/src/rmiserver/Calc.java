package rmiserver;

import java.rmi.RemoteException;
import java.rmi.server.RMIClientSocketFactory;
import java.rmi.server.RMIServerSocketFactory;
import java.rmi.server.UnicastRemoteObject;
import remoteapp.InterfaceCalc;
import remoteapp.PhanSo;

/** Bai 7.2.1: hien thuc lop Calc phia RMI Server. */
public class Calc extends UnicastRemoteObject implements InterfaceCalc {

    private static final long serialVersionUID = 1L;

    public Calc() throws RemoteException {
        super();
    }

    public Calc(int port, RMIClientSocketFactory csf, RMIServerSocketFactory ssf)
            throws RemoteException {
        super(port, csf, ssf);
    }

    @Override
    public int sum(int a, int b) throws RemoteException {
        try {
            return Math.addExact(a, b);
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException("Kết quả cộng vượt giới hạn số nguyên 32-bit!");
        }
    }

    @Override
    public PhanSo sum(PhanSo a, PhanSo b) throws RemoteException {
        if (a == null || b == null) {
            throw new IllegalArgumentException("Phân số không được rỗng!");
        }
        return a.sum(b);
    }
}
