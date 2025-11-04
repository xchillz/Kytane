package com.github.khronosdevs.raknet.binary;

import com.github.khronosdevs.entity.Entity;
import com.github.khronosdevs.entity.data.EntityData;
import com.github.khronosdevs.entity.data.EntityMetadata;
import com.github.khronosdevs.entity.data.impl.*;
import lombok.NonNull;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Map;
import java.util.UUID;

public final class Binary {

    //Triad: {0x00,0x00,0x01}<=>1
    public static int readTriad(byte @NonNull [] bytes) {
        return readInt(new byte[]{
                (byte) 0x00,
                bytes[0],
                bytes[1],
                bytes[2]
        });
    }

    public static byte @NonNull [] writeTriad(int value) {
        return new byte[]{
                (byte) ((value >>> 16) & 0xFF),
                (byte) ((value >>> 8) & 0xFF),
                (byte) (value & 0xFF)
        };
    }

    //LTriad: {0x01,0x00,0x00}<=>1
    public static int readLTriad(byte @NonNull [] bytes) {
        return readLInt(new byte[]{
                bytes[0],
                bytes[1],
                bytes[2],
                (byte) 0x00
        });
    }

    public static byte @NonNull [] writeLTriad(int value) {
        return new byte[]{
                (byte) (value & 0xFF),
                (byte) ((value >>> 8) & 0xFF),
                (byte) ((value >>> 16) & 0xFF)
        };
    }

    public static @NonNull UUID readUUID(byte[] bytes) {
        return new UUID(readLong(bytes), readLong(new byte[]{
                bytes[8],
                bytes[9],
                bytes[10],
                bytes[11],
                bytes[12],
                bytes[13],
                bytes[14],
                bytes[15]
        }));
    }

    public static byte @NonNull [] writeUUID(@NonNull UUID uuid) {
        return appendBytes(writeLong(uuid.getMostSignificantBits()), writeLong(uuid.getLeastSignificantBits()));
    }

    public static byte @NonNull [] writeMetadata(@NonNull EntityMetadata metadata) {
        BinaryStream stream = new BinaryStream();
        Map<Integer, EntityData<?>> map = metadata.getMap();
        for (int id : map.keySet()) {
            EntityData<?> d = map.get(id);
            stream.putByte((byte) (((d.getType() << 5) | (id & 0x1F)) & 0xff));
            switch (d.getType()) {
                case Entity.DATA_TYPE_BYTE:
                    stream.putByte(((ByteEntityData) d).getData());
                    break;
                case Entity.DATA_TYPE_SHORT:
                    stream.putLShort(((ShortEntityData) d).getData());
                    break;
                case Entity.DATA_TYPE_INT:
                    stream.putLInt(((IntEntityData) d).getData());
                    break;
                case Entity.DATA_TYPE_FLOAT:
                    stream.putLFloat(((FloatEntityData) d).getData());
                    break;
                case Entity.DATA_TYPE_STRING:
                    String s = ((StringEntityData) d).getData();
                    stream.putLShort(s.getBytes(StandardCharsets.UTF_8).length);
                    stream.put(s.getBytes(StandardCharsets.UTF_8));
                    break;
                case Entity.DATA_TYPE_SLOT:
                    SlotEntityData slot = (SlotEntityData) d;
                    stream.putLShort(slot.itemId);
                    stream.putByte((byte) slot.meta);
                    stream.putLShort(slot.count);
                    break;
                case Entity.DATA_TYPE_POS:
                    PositionEntityData pos = (PositionEntityData) d;
                    stream.putLInt(pos.x);
                    stream.putLInt(pos.y);
                    stream.putLInt(pos.z);
                    break;
                case Entity.DATA_TYPE_LONG:
                    stream.putLLong(((LongEntityData) d).getData());
                    break;
            }
        }

        stream.putByte((byte) 0x7f);
        return stream.getBuffer();
    }

    public static @NonNull EntityMetadata readMetadata(byte @NonNull [] payload) {
        int offset = 0;
        EntityMetadata m = new EntityMetadata();
        int b = payload[offset] & 0xff;
        ++offset;
        while (b != 0x7f && offset < payload.length) {
            int id = b & 0x1f;
            int type = b >> 5;

            EntityData<?> data;
            switch (type) {
                case Entity.DATA_TYPE_BYTE:
                    data = new ByteEntityData(id, (byte) (payload[offset] & 0xff));
                    ++offset;
                    break;
                case Entity.DATA_TYPE_SHORT:
                    data = new ShortEntityData(id, (short) readLShort(subBytes(payload, offset, 2)));
                    offset += 2;
                    break;
                case Entity.DATA_TYPE_INT:
                    data = new IntEntityData(id, readLInt(subBytes(payload, offset, 4)));
                    offset += 4;
                    break;
                case Entity.DATA_TYPE_FLOAT:
                    data = new FloatEntityData(id, readLFloat(subBytes(payload, offset, 4)));
                    offset += 4;
                    break;
                case Entity.DATA_TYPE_STRING:
                    int len = readLShort(subBytes(payload, offset, 2));
                    offset += 2;
                    String str = new String(subBytes(payload, offset, len));
                    offset += len;
                    data = new StringEntityData(id, str);
                    break;
                case Entity.DATA_TYPE_SLOT:
                    int blockId = readLShort(subBytes(payload, offset, 2));
                    offset += 2;
                    byte meta = payload[offset];
                    ++offset;
                    int count = readLShort(subBytes(payload, offset, 2));
                    offset += 2;
                    data = new SlotEntityData(id, blockId, meta, count);
                    break;
                case Entity.DATA_TYPE_POS:
                    int[] intArray = new int[3];
                    for (int i = 0; i < 3; ++i) {
                        intArray[i] = readLInt(subBytes(payload, offset, 4));
                        offset += 4;
                    }
                    data = new PositionEntityData(id, intArray[0], intArray[1], intArray[2]);
                    break;
                case Entity.DATA_TYPE_LONG:
                    data = new LongEntityData(id, readLLong(subBytes(payload, offset, 4)));
                    offset += 8;
                    break;
                default:
                    return new EntityMetadata();
            }

            m.put(data);
            b = payload[offset] & 0xff;
            ++offset;
        }

        return m;
    }

    public static boolean readBool(byte b) {
        return b == 0;
    }

    public static byte writeBool(boolean b) {
        return (byte) (b ? 0x01 : 0x00);
    }

    public static int readSignedByte(byte b) {
        return b & 0xFF;
    }

    public static byte writeByte(byte b) {
        return b;
    }

    public static int readShort(byte @NonNull [] bytes) {
        return ((bytes[0] & 0xFF) << 8) + (bytes[1] & 0xFF);
    }

    public static short readSignedShort(byte[] bytes) {
        return (short) readShort(bytes);
    }

    public static byte @NonNull [] writeShort(int s) {
        return new byte[]{
                (byte) ((s >>> 8) & 0xFF),
                (byte) (s & 0xFF)
        };
    }

    public static int readLShort(byte @NonNull [] bytes) {
        return (bytes[1] & 0xFF << 8) + (bytes[0] & 0xFF);
    }

    public static short readSignedLShort(byte[] bytes) {
        return (short) readLShort(bytes);
    }

    public static byte @NonNull [] writeLShort(int s) {
        s &= 0xffff;
        return new byte[]{
                (byte) (s & 0xFF),
                (byte) ((s >>> 8) & 0xFF)
        };
    }

    public static int readInt(byte @NonNull [] bytes) {
        return ((bytes[0] & 0xff) << 24) +
                ((bytes[1] & 0xff) << 16) +
                ((bytes[2] & 0xff) << 8) +
                (bytes[3] & 0xff);
    }

    public static byte @NonNull [] writeInt(int i) {
        return new byte[]{
                (byte) ((i >>> 24) & 0xFF),
                (byte) ((i >>> 16) & 0xFF),
                (byte) ((i >>> 8) & 0xFF),
                (byte) (i & 0xFF)
        };
    }

    public static int readLInt(byte @NonNull [] bytes) {
        return ((bytes[3] & 0xff) << 24) +
                ((bytes[2] & 0xff) << 16) +
                ((bytes[1] & 0xff) << 8) +
                (bytes[0] & 0xff);
    }

    public static byte @NonNull [] writeLInt(int i) {
        return new byte[]{
                (byte) (i & 0xFF),
                (byte) ((i >>> 8) & 0xFF),
                (byte) ((i >>> 16) & 0xFF),
                (byte) ((i >>> 24) & 0xFF)
        };
    }

    public static float readFloat(byte[] bytes) {
        return Float.intBitsToFloat(readInt(bytes));
    }

    public static byte @NonNull [] writeFloat(float f) {
        return writeInt(Float.floatToIntBits(f));
    }

    public static float readLFloat(byte[] bytes) {
        return Float.intBitsToFloat(readLInt(bytes));
    }

    public static byte @NonNull [] writeLFloat(float f) {
        return writeLInt(Float.floatToIntBits(f));
    }

    public static double readDouble(byte[] bytes) {
        return Double.longBitsToDouble(readLong(bytes));
    }

    public static byte @NonNull [] writeDouble(double d) {
        return writeLong(Double.doubleToLongBits(d));
    }

    public static double readLDouble(byte[] bytes) {
        return Double.longBitsToDouble(readLLong(bytes));
    }

    public static byte @NonNull [] writeLDouble(double d) {
        return writeLLong(Double.doubleToLongBits(d));
    }

    public static long readLong(byte @NonNull [] bytes) {
        return (((long) bytes[0] << 56) +
                ((long) (bytes[1] & 0xFF) << 48) +
                ((long) (bytes[2] & 0xFF) << 40) +
                ((long) (bytes[3] & 0xFF) << 32) +
                ((long) (bytes[4] & 0xFF) << 24) +
                ((bytes[5] & 0xFF) << 16) +
                ((bytes[6] & 0xFF) << 8) +
                ((bytes[7] & 0xFF)));
    }

    public static byte @NonNull [] writeLong(long l) {
        return new byte[]{
                (byte) (l >>> 56),
                (byte) (l >>> 48),
                (byte) (l >>> 40),
                (byte) (l >>> 32),
                (byte) (l >>> 24),
                (byte) (l >>> 16),
                (byte) (l >>> 8),
                (byte) (l)
        };
    }

    public static long readLLong(byte @NonNull [] bytes) {
        return (((long) bytes[7] << 56) +
                ((long) (bytes[6] & 0xFF) << 48) +
                ((long) (bytes[5] & 0xFF) << 40) +
                ((long) (bytes[4] & 0xFF) << 32) +
                ((long) (bytes[3] & 0xFF) << 24) +
                ((bytes[2] & 0xFF) << 16) +
                ((bytes[1] & 0xFF) << 8) +
                ((bytes[0] & 0xFF)));
    }

    public static byte @NonNull [] writeLLong(long l) {
        return new byte[]{
                (byte) (l),
                (byte) (l >>> 8),
                (byte) (l >>> 16),
                (byte) (l >>> 24),
                (byte) (l >>> 32),
                (byte) (l >>> 40),
                (byte) (l >>> 48),
                (byte) (l >>> 56),
        };
    }

    public static byte @NonNull [] reserveBytes(byte @NonNull [] bytes) {
        byte[] newBytes = new byte[bytes.length];
        for (int i = 0; i < bytes.length; i++) {
            newBytes[bytes.length - 1 - i] = bytes[i];
        }
        return newBytes;
    }

    public static String bytesToHexString(byte[] src) {
        return bytesToHexString(src, false);
    }

    public static String bytesToHexString(byte[] src, boolean blank) {
        StringBuilder stringBuilder = new StringBuilder();
        if (src == null || src.length == 0) {
            return null;
        }

        for (byte b : src) {
            if (!(stringBuilder.isEmpty()) && blank) {
                stringBuilder.append(" ");
            }
            int v = b & 0xFF;
            String hv = Integer.toHexString(v);
            if (hv.length() < 2) {
                stringBuilder.append(0);
            }
            stringBuilder.append(hv);
        }
        return stringBuilder.toString().toUpperCase();
    }

    public static byte[] hexStringToBytes(String hexString) {
        if (hexString == null || hexString.isEmpty()) {
            return null;
        }
        String str = "0123456789ABCDEF";
        hexString = hexString.toUpperCase().replace(" ", "");
        int length = hexString.length() / 2;
        char[] hexChars = hexString.toCharArray();
        byte[] d = new byte[length];
        for (int i = 0; i < length; i++) {
            int pos = i * 2;
            d[i] = (byte) (((byte) str.indexOf(hexChars[pos]) << 4) | ((byte) str.indexOf(hexChars[pos + 1])));
        }
        return d;
    }

    public static byte @NonNull [] subBytes(byte @NonNull [] bytes, int start, int length) {
        int len = Math.min(bytes.length, start + length);
        return Arrays.copyOfRange(bytes, start, len);
    }

    public static byte @NonNull [] subBytes(byte[] bytes, int start) {
        return subBytes(bytes, start, bytes.length - start);
    }

    public static byte @NonNull [][] splitBytes(byte @NonNull [] bytes, int chunkSize) {
        byte[][] splits = new byte[(bytes.length + chunkSize - 1) / chunkSize][chunkSize];
        int chunks = 0;

        for (int i = 0; i < bytes.length; i += chunkSize) {
            if ((bytes.length - i) > chunkSize) {
                splits[chunks] = Arrays.copyOfRange(bytes, i, i + chunkSize);
            } else {
                splits[chunks] = Arrays.copyOfRange(bytes, i, bytes.length);
            }
            chunks++;
        }

        return splits;
    }

    public static byte @NonNull [] appendBytes(byte @NonNull [][] bytes) {
        int length = 0;
        for (byte[] b : bytes) {
            length += b.length;
        }
        ByteBuffer buffer = ByteBuffer.allocate(length);
        for (byte[] b : bytes) {
            buffer.put(b);
        }
        return buffer.array();
    }

    public static byte @NonNull [] appendBytes(byte byte1, byte @NonNull []... bytes2) {
        int length = 1;
        for (byte[] bytes : bytes2) {
            length += bytes.length;
        }
        ByteBuffer buffer = ByteBuffer.allocate(length);
        buffer.put(byte1);
        for (byte[] bytes : bytes2) {
            buffer.put(bytes);
        }
        return buffer.array();
    }

    public static byte @NonNull [] appendBytes(byte @NonNull [] bytes1, byte @NonNull []... bytes2) {
        int length = bytes1.length;
        for (byte[] bytes : bytes2) {
            length += bytes.length;
        }
        ByteBuffer buffer = ByteBuffer.allocate(length);
        buffer.put(bytes1);
        for (byte[] bytes : bytes2) {
            buffer.put(bytes);
        }
        return buffer.array();
    }
}
