package com.github.khronosdevs.raknet.server;

import com.github.khronosdevs.logger.ThreadedLogger;
import io.netty.bootstrap.Bootstrap;
import io.netty.buffer.Unpooled;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.DatagramPacket;
import io.netty.channel.socket.nio.NioDatagramChannel;
import lombok.RequiredArgsConstructor;

import java.net.InetSocketAddress;
import java.util.concurrent.ConcurrentLinkedQueue;

@RequiredArgsConstructor
public final class UDPServerSocket extends ChannelInboundHandlerAdapter {

    private final ThreadedLogger logger;
    private MultithreadEventLoopGroup group;
    private Channel channel;

    private final ConcurrentLinkedQueue<DatagramPacket> packets = new ConcurrentLinkedQueue<>();

    public void start(String interfaz, int port) {
        try {
            Bootstrap bootstrap = new Bootstrap();
            this.group = new NioEventLoopGroup();
            bootstrap
                    .group(this.group)
                    .channel(NioDatagramChannel.class)
                    .handler(this);
            this.channel = bootstrap.bind(interfaz, port).sync().channel();
        } catch (Exception e) {
            this.logger.error("**** FAILED TO BIND TO " + interfaz + ":" + port + "!");
            this.logger.error("Perhaps a server is already running on that port?");
            System.exit(1);
        }
    }

    public void stop() {
        this.group.shutdownGracefully();
        try {
            this.channel.closeFuture().sync();
        } catch (Exception e) {
            this.logger.warn(e.getMessage(), e);
        }
    }

    public DatagramPacket readPacket() {
        return this.packets.poll();
    }

    public int writePacket(byte[] data, String dest, int port) {
        return this.writePacket(data, new InetSocketAddress(dest, port));
    }

    public int writePacket(byte[] data, InetSocketAddress dest) {
        channel.writeAndFlush(new DatagramPacket(Unpooled.wrappedBuffer(data), dest));
        return data.length;
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) {
        this.packets.add((DatagramPacket) msg);
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        this.logger.warn(cause.getMessage(), cause);
    }
}
