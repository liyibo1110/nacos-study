package com.github.liyibo1110.nacos.api.utils;

import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.UnknownHostException;
import java.util.Enumeration;

/**
 * Net相关工具类。
 * @author liyibo
 * @date 2026-05-14 11:11
 */
public final class NetUtils {

    private NetUtils() {

    }

    private static final String CLIENT_LOCAL_IP_PROPERTY = "com.github.liyibo1110.nacos.client.local.ip";

    private static final String CLIENT_LOCAL_PREFER_HOSTNAME_PROPERTY = "com.github.liyibo1110.nacos.client.local.preferHostname";

    private static final String LEGAL_LOCAL_IP_PROPERTY = "java.net.preferIPv6Addresses";

    private static final String DEFAULT_SOLVE_FAILED_RETURN = "resolve_failed";

    private static String localIp;

    /**
     * 获取local ip
     */
    public static String localIp() {
        if (!StringUtils.isEmpty(localIp))
            return localIp;
        if (System.getProperties().containsKey(CLIENT_LOCAL_IP_PROPERTY))
            return localIp = System.getProperty(CLIENT_LOCAL_IP_PROPERTY, getAddress());
        localIp = getAddress();
        return localIp;
    }

    private static String getAddress() {
        InetAddress inetAddress = findFirstNonLoopbackAddress();
        if (inetAddress == null)
            return DEFAULT_SOLVE_FAILED_RETURN;

        boolean preferHost = Boolean.parseBoolean(System.getProperty(CLIENT_LOCAL_PREFER_HOSTNAME_PROPERTY));
        return preferHost ? inetAddress.getHostName() : inetAddress.getHostAddress();
    }

    /**
     * 返回第一个非loopback对应的InetAddress
     * @return
     */
    private static InetAddress findFirstNonLoopbackAddress() {
        InetAddress result = null;

        try {
            int lowest = Integer.MAX_VALUE;
            for (Enumeration<NetworkInterface> nics = NetworkInterface.getNetworkInterfaces();
                 nics.hasMoreElements(); ) {
                NetworkInterface ifc = nics.nextElement();
                if (ifc.isUp()) {
                    if (ifc.getIndex() < lowest || result == null)
                        lowest = ifc.getIndex();
                    else
                        continue;

                    for (Enumeration<InetAddress> addrs = ifc.getInetAddresses(); addrs.hasMoreElements(); ) {
                        InetAddress address = addrs.nextElement();
                        boolean isLegalIpVersion = Boolean.parseBoolean(System.getProperty(LEGAL_LOCAL_IP_PROPERTY))
                                ? address instanceof Inet6Address
                                : address instanceof Inet4Address;
                        if (isLegalIpVersion && !address.isLoopbackAddress())
                            result = address;
                    }
                }
            }
        } catch (Exception ignore) {

        }

        if (result != null)
            return result;

        try {
            return InetAddress.getLocalHost();
        } catch (UnknownHostException ignore) {

        }

        return null;

    }
}
