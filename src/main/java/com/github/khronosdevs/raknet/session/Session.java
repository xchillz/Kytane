package com.github.khronosdevs.raknet.session;

import com.github.khronosdevs.raknet.RakNet;
import com.github.khronosdevs.raknet.binary.Binary;
import com.github.khronosdevs.raknet.binary.BinaryStream;
import com.github.khronosdevs.raknet.protocol.DataPacket;
import com.github.khronosdevs.raknet.protocol.EncapsulatedPacket;
import com.github.khronosdevs.raknet.protocol.Packet;
import com.github.khronosdevs.raknet.protocol.impl.*;
import com.github.khronosdevs.raknet.session.service.PacketService;
import com.github.khronosdevs.raknet.session.service.SessionService;
import com.github.khronosdevs.raknet.session.service.StreamService;
import lombok.Getter;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public final class Session {

    public final static int STATE_UNCONNECTED = 0;
    public final static int STATE_CONNECTING_1 = 1;
    public final static int STATE_CONNECTING_2 = 2;
    public final static int STATE_CONNECTED = 3;

    public final static int MAX_SPLIT_SIZE = 128;
    public final static int MAX_SPLIT_COUNT = 4;

    public static final int WINDOW_SIZE = 2048;

    private int messageIndex = 0;
    private final Map<Integer, Integer> channelIndex = new ConcurrentHashMap<>();

    @Getter
    private final String address;
    @Getter
    private final int port;
    @Getter
    private int state = STATE_UNCONNECTED;
    //private List<EncapsulatedPacket> preJoinQueue = new ArrayList<>();
    private int mtuSize = 548; //Min size
    @Getter
    private long id = 0;
    private int splitID = 0;

    private int sendSeqNumber = 0;
    private int lastSeqNumber = -1;

    private long lastUpdate;

    @Getter
    private boolean isTemporal = true;

    private final List<DataPacket> packetToSend = new ArrayList<>();

    private boolean isActive;

    private Map<Integer, Integer> ACKQueue = new HashMap<>();
    private Map<Integer, Integer> NACKQueue = new HashMap<>();

    private final Map<Integer, DataPacket> recoveryQueue = new TreeMap<>();

    private final Map<Integer, Map<Integer, EncapsulatedPacket>> splitPackets = new HashMap<>();

    private final Map<Integer, Map<Integer, Integer>> needACK = new TreeMap<>();

    private DataPacket sendQueue;

    private int windowStart;
    private final Map<Integer, Integer> receivedWindow = new TreeMap<>();
    private int windowEnd;

    private int reliableWindowStart;
    private int reliableWindowEnd;
    private final Map<Integer, EncapsulatedPacket> reliableWindow = new TreeMap<>();
    private int lastReliableIndex = -1;

    private final StreamService streamService;
    private final SessionService sessionService;
    private final PacketService packetService;

    public Session(StreamService streamService, SessionService sessionService, PacketService packetService, String address, int port) {
        this.streamService = streamService;
        this.sessionService = sessionService;
        this.packetService = packetService;
        this.address = address;
        this.port = port;
        this.sendQueue = new DataPacketFour();
        this.lastUpdate = System.currentTimeMillis();
        this.isActive = false;
        this.windowStart = -1;
        this.windowEnd = WINDOW_SIZE;

        this.reliableWindowStart = 0;
        this.reliableWindowEnd = WINDOW_SIZE;

        for (int i = 0; i < 32; i++) {
            this.channelIndex.put(i, 0);
        }
    }

    public void update(long time) throws Exception {
        if (!this.isActive && (this.lastUpdate + 10000) < time) { //10 second timeout
            this.disconnect("timeout");

            return;
        }
        this.isActive = false;

        if (!this.ACKQueue.isEmpty()) {
            ACKPacket pk = new ACKPacket();
            pk.packets = new TreeMap<>(this.ACKQueue);
            this.sendPacket(pk);
            this.ACKQueue = new HashMap<>();
        }

        if (!this.NACKQueue.isEmpty()) {
            NACKPacket pk = new NACKPacket();
            pk.packets = new TreeMap<>(this.NACKQueue);
            this.sendPacket(pk);
            this.NACKQueue = new HashMap<>();
        }

        if (!this.packetToSend.isEmpty()) {
            int limit = 16;
            for (int i = 0; i < this.packetToSend.size(); i++) {
                DataPacket pk = this.packetToSend.get(i);
                pk.sendTime = time;
                pk.encode();
                this.recoveryQueue.put(pk.seqNumber, pk);
                this.packetToSend.remove(pk);
                this.sendPacket(pk);

                if (limit-- <= 0) {
                    break;
                }
            }
        }

        if (this.packetToSend.size() > WINDOW_SIZE) {
            this.packetToSend.clear();
        }

        if (!this.needACK.isEmpty()) {
            for (int identifierACK : new ArrayList<>(this.needACK.keySet())) {
                Map<Integer, Integer> indexes = this.needACK.get(identifierACK);
                if (indexes.isEmpty()) {
                    this.needACK.remove(identifierACK);
                    this.streamService.streamACK(this.getAddress() + ":" + this.getPort(), identifierACK);
                }
            }
        }

        for (int seq : new ArrayList<>(this.recoveryQueue.keySet())) {
            DataPacket pk = this.recoveryQueue.get(seq);
            if (pk.sendTime < System.currentTimeMillis() - 8000) {
                this.packetToSend.add(pk);
                this.recoveryQueue.remove(seq);
            } else {
                break;
            }
        }

        for (int seq : new ArrayList<>(this.receivedWindow.keySet())) {
            if (seq < this.windowStart) {
                this.receivedWindow.remove(seq);
            } else {
                break;
            }
        }

        this.sendQueue();
    }

    public void disconnect(String reason) throws Exception {
        this.sessionService.removeSession(this, reason);
    }

    private void sendPacket(Packet packet) throws IOException {
        this.packetService.sendPacket(packet, this.address, this.port);
    }

    public void sendQueue() throws IOException {
        if (!this.sendQueue.packets.isEmpty()) {
            this.sendQueue.seqNumber = sendSeqNumber++;
            this.sendPacket(sendQueue);
            this.sendQueue.sendTime = System.currentTimeMillis();
            this.recoveryQueue.put(this.sendQueue.seqNumber, this.sendQueue);
            this.sendQueue = new DataPacketFour();
        }
    }

    private void addToQueue(EncapsulatedPacket pk) throws Exception {
        addToQueue(pk, RakNet.PRIORITY_NORMAL);
    }

    private void addToQueue(EncapsulatedPacket pk, int flags) throws Exception {
        int priority = flags & 0b0000111;
        if (pk.needACK && pk.messageIndex != null) {
            if (!this.needACK.containsKey(pk.identifierACK)) {
                this.needACK.put(pk.identifierACK, new HashMap<>());
            }
            this.needACK.get(pk.identifierACK).put(pk.messageIndex, pk.messageIndex);
        }

        if (priority == RakNet.PRIORITY_IMMEDIATE) { //Skip queues
            DataPacket packet = new DataPacketZero();
            packet.seqNumber = this.sendSeqNumber++;
            if (pk.needACK) {
                packet.packets.add(pk.clone());
                pk.needACK = false;
            } else {
                packet.packets.add(pk.toBinary());
            }

            this.sendPacket(packet);
            packet.sendTime = System.currentTimeMillis();
            this.recoveryQueue.put(packet.seqNumber, packet);

            return;
        }
        int length = this.sendQueue.length();
        if (length + pk.getTotalLength() > this.mtuSize) {
            this.sendQueue();
        }

        if (pk.needACK) {
            this.sendQueue.packets.add(pk.clone());
            pk.needACK = false;
        } else {
            this.sendQueue.packets.add(pk.toBinary());
        }
    }

    public void addEncapsulatedToQueue(EncapsulatedPacket packet, int flags) throws Exception {
        if ((packet.needACK == (flags & RakNet.FLAG_NEED_ACK) > 0)) {
            this.needACK.put(packet.identifierACK, new HashMap<>());
        }

        if (packet.reliability == 2 ||
                packet.reliability == 3 ||
                packet.reliability == 4 ||
                packet.reliability == 6 ||
                packet.reliability == 7) {
            packet.messageIndex = this.messageIndex++;

            if (packet.reliability == 3) {
                int index = this.channelIndex.get(packet.orderChannel) + 1;
                packet.orderIndex = index;
                channelIndex.put(packet.orderChannel, index);
            }
        }

        if (packet.getTotalLength() + 4 > this.mtuSize) {
            byte[][] buffers = Binary.splitBytes(packet.buffer, this.mtuSize - 34);
            int splitID = ++this.splitID % 65536;
            for (int count = 0; count < buffers.length; count++) {
                byte[] buffer = buffers[count];
                EncapsulatedPacket pk = new EncapsulatedPacket();
                pk.splitID = splitID;
                pk.hasSplit = true;
                pk.splitCount = buffers.length;
                pk.reliability = packet.reliability;
                pk.splitIndex = count;
                pk.buffer = buffer;
                if (count > 0) {
                    pk.messageIndex = this.messageIndex++;
                } else {
                    pk.messageIndex = packet.messageIndex;
                }
                if (pk.reliability == 3) {
                    pk.orderChannel = packet.orderChannel;
                    pk.orderIndex = packet.orderIndex;
                }
                this.addToQueue(pk, flags | RakNet.PRIORITY_IMMEDIATE);
            }
        } else {
            this.addToQueue(packet, flags);
        }
    }

    private void handleSplit(EncapsulatedPacket packet) throws Exception {
        if (packet.splitCount >= MAX_SPLIT_SIZE || packet.splitIndex >= MAX_SPLIT_SIZE || packet.splitIndex < 0) {
            return;
        }

        if (!this.splitPackets.containsKey(packet.splitID)) {
            if (this.splitPackets.size() >= MAX_SPLIT_COUNT) {
                return;
            }
            this.splitPackets.put(packet.splitID, new HashMap<>() {{
                put(packet.splitIndex, packet);
            }});
        } else {
            this.splitPackets.get(packet.splitID).put(packet.splitIndex, packet);
        }

        if (this.splitPackets.get(packet.splitID).size() == packet.splitCount) {
            EncapsulatedPacket pk = new EncapsulatedPacket();
            BinaryStream stream = new BinaryStream();
            for (int i = 0; i < packet.splitCount; i++) {
                stream.put(this.splitPackets.get(packet.splitID).get(i).buffer);
            }
            pk.buffer = stream.getBuffer();
            pk.length = pk.buffer.length;
            this.splitPackets.remove(packet.splitID);

            this.handleEncapsulatedPacketRoute(pk);
        }
    }

    private void handleEncapsulatedPacket(EncapsulatedPacket packet) throws Exception {
        if (packet.messageIndex == null) {
            this.handleEncapsulatedPacketRoute(packet);
        } else {
            if (packet.messageIndex < this.reliableWindowStart || packet.messageIndex > this.reliableWindowEnd) {
                return;
            }

            if ((packet.messageIndex - this.lastReliableIndex) == 1) {
                this.lastReliableIndex++;
                this.reliableWindowStart++;
                this.reliableWindowEnd++;
                this.handleEncapsulatedPacketRoute(packet);

                if (!this.reliableWindow.isEmpty()) {
                    TreeMap<Integer, EncapsulatedPacket> sortedMap = new TreeMap<>(this.reliableWindow);

                    for (int index : sortedMap.keySet()) {
                        EncapsulatedPacket pk = this.reliableWindow.get(index);

                        if ((index - this.lastReliableIndex) != 1) {
                            break;
                        }

                        this.lastReliableIndex++;
                        this.reliableWindowStart++;
                        this.reliableWindowEnd++;
                        this.handleEncapsulatedPacketRoute(pk);
                        this.reliableWindow.remove(index);
                    }
                }
            } else {
                this.reliableWindow.put(packet.messageIndex, packet);
            }
        }

    }

    private void handleEncapsulatedPacketRoute(EncapsulatedPacket packet) throws Exception {
        if (packet.hasSplit) {
            if (this.state == STATE_CONNECTED) {
                this.handleSplit(packet);
            }
            return;
        }

        byte id = packet.buffer[0];
        if ((id & 0xff) < 0x80) { //internal data packet
            if (state == STATE_CONNECTING_2) {
                if (id == ClientConnectDataPacket.ID) {
                    ClientConnectDataPacket dataPacket = new ClientConnectDataPacket();
                    dataPacket.buffer = packet.buffer;
                    dataPacket.decode();
                    ServerHandshakeDataPacket pk = new ServerHandshakeDataPacket();
                    pk.address = this.address;
                    pk.port = this.port;
                    pk.sendPing = dataPacket.sendPing;
                    pk.sendPong = dataPacket.sendPing + 1000L;
                    pk.encode();

                    EncapsulatedPacket sendPacket = new EncapsulatedPacket();
                    sendPacket.reliability = 0;
                    sendPacket.buffer = pk.buffer;
                    this.addToQueue(sendPacket, RakNet.PRIORITY_IMMEDIATE);
                } else if (id == ClientHandshakeDataPacket.ID) {
                    ClientHandshakeDataPacket dataPacket = new ClientHandshakeDataPacket();
                    dataPacket.buffer = packet.buffer;
                    dataPacket.decode();

                    if (dataPacket.port == this.sessionService.getPort()) {
                        this.state = STATE_CONNECTED; //FINALLY!
                        this.isTemporal = false;
                        this.streamService.streamOpen(this);
                    }
                }
            } else if (id == ClientDisconnectDataPacket.ID) {
                disconnect("client disconnect");
            } else if (id == PingDataPacket.ID) {
                PingDataPacket dataPacket = new PingDataPacket();
                dataPacket.buffer = packet.buffer;
                dataPacket.decode();

                PongDataPacket pk = new PongDataPacket();
                pk.pingID = dataPacket.pingID;
                pk.encode();

                EncapsulatedPacket sendPacket = new EncapsulatedPacket();
                sendPacket.reliability = 0;
                sendPacket.buffer = pk.buffer;
                this.addToQueue(sendPacket);

                //Latency measurement
                PingDataPacket pingPacket = new PingDataPacket();
                pingPacket.pingID = System.currentTimeMillis();
                pingPacket.encode();

                sendPacket = new EncapsulatedPacket();
                sendPacket.reliability = 0;
                sendPacket.buffer = pingPacket.buffer;
                this.addToQueue(sendPacket);
            } else if (id == PongDataPacket.ID) {
                if (state == STATE_CONNECTED) {
                    PongDataPacket dataPacket = new PongDataPacket();
                    dataPacket.buffer = packet.buffer;
                    dataPacket.decode();

                    if (state == STATE_CONNECTED) {
                        PingDataPacket pingPacket = new PingDataPacket();
                        pingPacket.pingID = (System.currentTimeMillis() - dataPacket.pingID) / 10;
                        pingPacket.encode();
                        packet.buffer = pingPacket.buffer;
                        this.streamService.streamEncapsulated(this, packet, RakNet.PRIORITY_NORMAL);
                    }
                }
            }
        } else if (state == STATE_CONNECTED) {
            this.streamService.streamEncapsulated(this, packet, RakNet.PRIORITY_NORMAL);
        } else {
            this.sessionService.getLogger().debug("Received packet before connection: "+Binary.bytesToHexString(packet.buffer));
        }
    }

    public void handlePacket(Packet packet) throws Exception {
        this.isActive = true;
        this.lastUpdate = System.currentTimeMillis();
        if (this.state == STATE_CONNECTED || this.state == STATE_CONNECTING_2) {
            if (((packet.buffer[0] & 0xff) >= 0x80 || (packet.buffer[0] & 0xff) <= 0x8f) && packet instanceof DataPacket dp) {
                dp.decode();

                if (dp.seqNumber < this.windowStart || dp.seqNumber > this.windowEnd || this.receivedWindow.containsKey(dp.seqNumber)) {
                    return;
                }

                int diff = dp.seqNumber - this.lastSeqNumber;

                this.NACKQueue.remove(dp.seqNumber);
                this.ACKQueue.put(dp.seqNumber, dp.seqNumber);
                this.receivedWindow.put(dp.seqNumber, dp.seqNumber);

                if (diff != 1) {
                    for (int i = this.lastSeqNumber + 1; i < dp.seqNumber; i++) {
                        if (!this.receivedWindow.containsKey(i)) {
                            this.NACKQueue.put(i, i);
                        }
                    }
                }

                if (diff >= 1) {
                    this.lastSeqNumber = dp.seqNumber;
                    this.windowStart += diff;
                    this.windowEnd += diff;
                }

                for (Object pk : dp.packets) {
                    if (pk instanceof EncapsulatedPacket) {
                        this.handleEncapsulatedPacket((EncapsulatedPacket) pk);
                    }
                }
            } else {
                if (packet instanceof ACKPacket) {
                    packet.decode();
                    for (int seq : new ArrayList<>(((ACKPacket) packet).packets.values())) {
                        if (this.recoveryQueue.containsKey(seq)) {
                            for (Object pk : this.recoveryQueue.get(seq).packets) {
                                if (pk instanceof EncapsulatedPacket && ((EncapsulatedPacket) pk).needACK && ((EncapsulatedPacket) pk).messageIndex != null) {
                                    if (this.needACK.containsKey(((EncapsulatedPacket) pk).identifierACK)) {
                                        this.needACK.get(((EncapsulatedPacket) pk).identifierACK).remove(((EncapsulatedPacket) pk).messageIndex);
                                    }
                                }
                            }
                            this.recoveryQueue.remove(seq);
                        }
                    }
                } else if (packet instanceof NACKPacket) {
                    packet.decode();
                    for (int seq : new ArrayList<>(((NACKPacket) packet).packets.values())) {
                        if (this.recoveryQueue.containsKey(seq)) {
                            DataPacket pk = this.recoveryQueue.get(seq);
                            pk.seqNumber = this.sendSeqNumber++;
                            this.packetToSend.add(pk);
                            this.recoveryQueue.remove(seq);
                        }
                    }
                }
            }
        } else if ((packet.buffer[0] & 0xff) > 0x00 || (packet.buffer[0] & 0xff) < 0x80) { //Not Data packet :)
            packet.decode();
            if (packet instanceof OpenConnectionRequestOne) {
                OpenConnectionReplyOne pk = new OpenConnectionReplyOne();
                pk.mtuSize = ((OpenConnectionRequestOne) packet).mtuSize;
                pk.serverID = this.sessionService.getServerId();
                this.sendPacket(pk);
                this.state = STATE_CONNECTING_1;
            } else if (this.state == STATE_CONNECTING_1 && packet instanceof OpenConnectionRequestTwo) {
                this.id = ((OpenConnectionRequestTwo) packet).clientID;
                if (((OpenConnectionRequestTwo) packet).serverPort == this.sessionService.getPort()) {
                    this.mtuSize = Math.min(Math.abs(((OpenConnectionRequestTwo) packet).mtuSize), 1464); //Max size, do not allow creating large buffers to fill server memory
                    OpenConnectionReplyTwo pk = new OpenConnectionReplyTwo();
                    pk.mtuSize = (short) this.mtuSize;
                    pk.serverID = this.sessionService.getServerId();
                    pk.clientAddress = this.address;
                    pk.clientPort = this.port;
                    this.sendPacket(pk);
                    this.state = STATE_CONNECTING_2;
                }
            }
        }
    }

    public void close() throws Exception {
        byte[] data = new byte[]{0x60, 0x00, 0x08, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x15}; //CLIENT_DISCONNECT packet 0x15
        this.addEncapsulatedToQueue(EncapsulatedPacket.fromBinary(data), RakNet.PRIORITY_IMMEDIATE);
    }
}
