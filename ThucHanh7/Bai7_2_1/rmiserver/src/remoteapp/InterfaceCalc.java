package remoteapp;

import java.rmi.Remote;
import java.rmi.RemoteException;

/** Bai 7.2.1: Remote Interface khai bao cac phuong thuc cong so nguyen va cong phan so. */
public interface InterfaceCalc extends Remote {

    public int sum(int a, int b) throws RemoteException;

    public PhanSo sum(PhanSo a, PhanSo b) throws RemoteException;
}
