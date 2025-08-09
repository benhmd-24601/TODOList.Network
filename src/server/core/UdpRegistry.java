package server.core;

import java.net.InetAddress;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class UdpRegistry {
    private static final Map<String, Endpoint> map = new ConcurrentHashMap<>();

    public static void register(String username, InetAddress addr, int port) {
        map.put(username, new Endpoint(addr, port));
    }
    public static Endpoint get(String username) { return map.get(username); }

    public static class Endpoint {
        public final InetAddress addr; public final int port;
        public Endpoint(InetAddress a, int p) { addr=a; port=p; }
    }
}
