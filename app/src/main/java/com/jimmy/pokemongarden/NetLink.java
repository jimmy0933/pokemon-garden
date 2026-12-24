package com.jimmy.pokemongarden;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.InterfaceAddress;
import java.net.NetworkInterface;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/** 同一個 Wi-Fi 內的一對一連線：UDP 廣播找房間、TCP 傳一行一則的訊息。不依賴 Android，可在一般 JVM 測試。 */
public class NetLink {
    public interface Listener { void on(String type, String data); }

    static final int PORT = 47811, MAX_LINE = 200_000, PING_MS = 2000, DEAD_MS = 8000;
    private static final String ASK = "NIGHTSNACK?", ANS = "NIGHTSNACK!";
    private final Listener out;
    private Session cur;

    public NetLink(Listener l) { out = l; }

    public synchronized void host() { close(); cur = new Session(); cur.host(); }
    public synchronized void find() { close(); cur = new Session(); cur.find(); }
    public synchronized void join(String ip) { close(); cur = new Session(); cur.join(ip); }
    public synchronized void send(String line) { if (cur != null) cur.send(line); }
    public synchronized void close() { if (cur != null) { cur.stop(); cur = null; } }

    /** 本機在區域網路的 IPv4；優先 Wi-Fi 與熱點介面，略過行動網路與 VPN。 */
    public static String myIp() {
        String best = ""; int score = 0;
        try {
            for (NetworkInterface n : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                String name = n.getName();
                if (!n.isUp() || n.isLoopback() || name.matches("(rmnet|ccmni|pdp|tun|ppp|wwan|dummy|v4-|clat).*")) continue;
                for (InetAddress a : Collections.list(n.getInetAddresses())) {
                    if (!(a instanceof Inet4Address) || a.isLinkLocalAddress()) continue;
                    int s = name.matches("(wlan|swlan|ap|softap|wifi).*") ? 3 : a.isSiteLocalAddress() ? 2 : 1;
                    if (s > score) { score = s; best = a.getHostAddress(); }
                }
            }
        } catch (Exception ignored) { }
        return best;
    }

    private static void quiet(AutoCloseable c) { if (c != null) try { c.close(); } catch (Exception ignored) { } }

    private class Session {
        volatile boolean dead;
        final List<AutoCloseable> open = new ArrayList<>();
        volatile Peer peer;

        void emit(String t, String d) { if (!dead) out.on(t, d); }
        void run(String name, Runnable r) { Thread t = new Thread(r, "net-" + name); t.setDaemon(true); t.start(); }
        synchronized boolean keep(AutoCloseable c) { if (dead) { quiet(c); return false; } open.add(c); return true; }
        void stop() {
            List<AutoCloseable> l;
            synchronized (this) { dead = true; l = new ArrayList<>(open); }
            Peer p = peer; run("stop", () -> { if (p != null) p.shut(); for (AutoCloseable c : l) quiet(c); });
        }
        void send(String line) { Peer p = peer; if (p != null) p.q.offer(line); }

        void host() {
            run("accept", () -> {
                ServerSocket ss = null;
                // 剛關掉的舊房間可能還沒放開連接埠，稍等再試
                for (int i = 0; ss == null && !dead; i++) {
                    ServerSocket t = null;
                    try { t = new ServerSocket(); t.setReuseAddress(true); t.bind(new InetSocketAddress(PORT), 2); ss = t; }
                    catch (IOException e) { quiet(t); if (i >= 10) { emit("err", "port"); return; } pause(150); }
                }
                if (ss == null || !keep(ss)) return;
                emit("ready", myIp());
                run("answer", this::answer);
                while (!dead) try {
                    Socket s = ss.accept();
                    if (peer != null) { quiet(s); continue; }
                    attach(s);
                } catch (IOException e) { if (!dead) pause(200); }
            });
        }
        void answer() {
            try {
                DatagramSocket u = new DatagramSocket(null); u.setReuseAddress(true); u.bind(new InetSocketAddress(PORT)); if (!keep(u)) return;
                byte[] buf = new byte[64], ans = ANS.getBytes(StandardCharsets.US_ASCII);
                while (!dead) {
                    DatagramPacket p = new DatagramPacket(buf, buf.length); u.receive(p);
                    if (peer == null && ASK.equals(new String(p.getData(), 0, p.getLength(), StandardCharsets.US_ASCII)))
                        u.send(new DatagramPacket(ans, ans.length, p.getSocketAddress()));
                }
            } catch (IOException ignored) { /* 找不到房間時仍可輸入房號 */ }
        }
        void find() {
            run("find", () -> {
                try {
                    DatagramSocket u = new DatagramSocket(); u.setBroadcast(true); u.setSoTimeout(250); if (!keep(u)) return;
                    byte[] ask = ASK.getBytes(StandardCharsets.US_ASCII), buf = new byte[64]; long next = 0;
                    while (!dead) {
                        if (System.currentTimeMillis() >= next) { next = System.currentTimeMillis() + 1000; for (InetAddress a : targets()) try { u.send(new DatagramPacket(ask, ask.length, a, PORT)); } catch (IOException ignored) { } }
                        try {
                            DatagramPacket p = new DatagramPacket(buf, buf.length); u.receive(p);
                            if (ANS.equals(new String(p.getData(), 0, p.getLength(), StandardCharsets.US_ASCII))) emit("room", p.getAddress().getHostAddress());
                        } catch (SocketTimeoutException ignored) { }
                    }
                } catch (IOException e) { emit("err", "find"); }
            });
        }
        List<InetAddress> targets() throws IOException {
            List<InetAddress> l = new ArrayList<>(); l.add(InetAddress.getByName("255.255.255.255"));
            for (NetworkInterface n : Collections.list(NetworkInterface.getNetworkInterfaces())) if (n.isUp() && !n.isLoopback())
                for (InterfaceAddress a : n.getInterfaceAddresses()) if (a.getBroadcast() != null) l.add(a.getBroadcast());
            return l;
        }
        void join(String ip) {
            run("join", () -> {
                Socket s = new Socket(); if (!keep(s)) return;
                try { if (!ip.matches("\\d{1,3}(\\.\\d{1,3}){3}")) throw new IOException("ip"); s.connect(new InetSocketAddress(ip, PORT), 4000); attach(s); }
                catch (IOException e) { quiet(s); emit("err", "join"); }
            });
        }
        void attach(Socket s) throws IOException {
            s.setTcpNoDelay(true); s.setSoTimeout(DEAD_MS); Peer p = new Peer(this, s); peer = p; if (dead) { p.shut(); return; }
            emit("open", s.getInetAddress().getHostAddress()); run("write", p::write); run("read", p::read);
        }
        void pause(int ms) { try { Thread.sleep(ms); } catch (InterruptedException ignored) { } }
    }

    private static class Peer {
        final Session ses; final Socket s; final LinkedBlockingQueue<String> q = new LinkedBlockingQueue<>(400);
        Peer(Session ses, Socket s) { this.ses = ses; this.s = s; }
        void shut() { quiet(s); }
        void write() {
            try {
                OutputStream o = s.getOutputStream();
                while (!s.isClosed()) { String l = q.poll(PING_MS, TimeUnit.MILLISECONDS); o.write(((l == null ? "" : l.replace('\n', ' ')) + "\n").getBytes(StandardCharsets.UTF_8)); o.flush(); } // 空行＝心跳
            } catch (Exception ignored) { }
            shut();
        }
        void read() {
            try {
                BufferedReader r = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8)); StringBuilder b = new StringBuilder(); int c;
                while ((c = r.read()) >= 0) {
                    if (c != '\n') { b.append((char) c); if (b.length() > MAX_LINE) break; continue; }
                    if (b.length() > 0) { ses.emit("msg", b.toString()); b.setLength(0); }
                }
            } catch (IOException ignored) { }
            shut(); if (ses.peer == this) ses.peer = null; ses.emit("close", "");
        }
    }
}
