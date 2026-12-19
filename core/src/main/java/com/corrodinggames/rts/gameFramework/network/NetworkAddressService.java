package com.corrodinggames.rts.gameFramework.network;

import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.PerformanceProfiler;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.utility.Log;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.Enumeration;

/**
 * 本机网络地址的枚举、摘要与慢查询缓存。
 *
 * <p>从 {@link NetworkEngine} 拆出的结构整理，方法体与调用顺序保持原样。
 * 慢查询缓存字段仍留在 {@code NetworkEngine.engineInstances}，语义不变。
 */
final class NetworkAddressService {

    private final NetworkEngine engine;

    NetworkAddressService(NetworkEngine engine) {
        this.engine = engine;
    }

    String getPrimaryLocalIpAddress() {
        ArrayList localIpAddressList = getLocalIpAddressList();
        if (localIpAddressList == null || localIpAddressList.size() == 0) {
            return null;
        }
        return (String) localIpAddressList.get(0);
    }

    String getLocalIpAddressSummary() {
        ArrayList<String> localIpAddressList = getLocalIpAddressList();
        if (localIpAddressList == null || localIpAddressList.size() == 0) {
            return null;
        }
        String str = VariableScope.nullOrMissingString;
        boolean z = true;
        for (String str2 : localIpAddressList) {
            if (z) {
                z = false;
            } else {
                str = str + ", ";
            }
            str = str + str2;
        }
        return str;
    }

    ArrayList getLocalIpAddressList() {
        ArrayList arrayListD;
        if (NetworkEngine.engineInstances != null) {
            return new ArrayList(NetworkEngine.engineInstances);
        }
        long jA = PerformanceProfiler.a();
        ArrayList arrayListD2 = getLocalNetworkAddresses(true);
        if (arrayListD2 != null && arrayListD2.size() > 0) {
            arrayListD = arrayListD2;
        } else {
            arrayListD = getLocalNetworkAddresses(false);
        }
        double dA = PerformanceProfiler.a(jA);
        if (dA > 2.0d) {
            GameEngine.logColored("getLocalIpAddressList was slow, taking:" + PerformanceProfiler.a(dA));
        }
        if (dA > 10.0d && arrayListD != null && arrayListD.size() > 0) {
            GameEngine.log("getLocalIpAddressList: creating cache");
            NetworkEngine.engineInstances = new ArrayList(arrayListD);
        }
        return arrayListD;
    }

    String getHardwareAddressHash() {
        String str = null;
        try {
            Enumeration<NetworkInterface> networkInterfaces = NetworkInterface.getNetworkInterfaces();
            while (true) {
                if (!networkInterfaces.hasMoreElements()) {
                    break;
                }
                byte[] hardwareAddress = networkInterfaces.nextElement().getHardwareAddress();
                if (hardwareAddress != null) {
                    String strTrim = new String(hardwareAddress).trim();
                    if (strTrim.length() > 2) {
                        str = strTrim;
                        break;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (str != null) {
            return Utility.sha256ShortHash(str);
        }
        return "[blank]";
    }

    ArrayList getLocalNetworkAddresses(boolean z) {
        ArrayList arrayList = new ArrayList();
        try {
            Enumeration<NetworkInterface> networkInterfaces = NetworkInterface.getNetworkInterfaces();
            while (networkInterfaces.hasMoreElements()) {
                Enumeration<InetAddress> inetAddresses = networkInterfaces.nextElement().getInetAddresses();
                while (inetAddresses.hasMoreElements()) {
                    InetAddress inetAddressNextElement = inetAddresses.nextElement();
                    if (!inetAddressNextElement.isLoopbackAddress()) {
                        String string = inetAddressNextElement.getHostAddress().toString();
                        if (!string.contains("%")) {
                            if (!z) {
                                arrayList.add(string);
                            } else if (string.contains(".")) {
                                arrayList.add(string);
                            }
                        }
                    }
                }
            }
        } catch (SocketException e) {
            Log.d("RustedWarfare", e.toString());
        }
        return arrayList;
    }
}
