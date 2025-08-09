package server.core;

import com.google.gson.JsonObject;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.nio.charset.StandardCharsets;
import java.util.Set;

public class UdpNotifier {
    public static void notifyMembers(Set<String> members, String actor, JsonObject payload) {
        for (String m : members) {
            if (m.equals(actor)) continue;
            UdpRegistry.Endpoint ep = UdpRegistry.get(m);
            if (ep == null) continue;
            try (DatagramSocket sock = new DatagramSocket()) {
                byte[] data = payload.toString().getBytes(StandardCharsets.UTF_8);
                DatagramPacket packet = new DatagramPacket(data, data.length, ep.addr, ep.port);
                sock.send(packet);
            } catch (Exception ignored) {}
        }
    }
}