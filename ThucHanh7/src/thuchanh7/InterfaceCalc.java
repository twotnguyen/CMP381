package thuchanh7;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface InterfaceCalc extends Remote {

    int cong(int so1, int so2) throws RemoteException;

    Phanso cong(Phanso phanSoA, Phanso phanSoB) throws RemoteException;
}
