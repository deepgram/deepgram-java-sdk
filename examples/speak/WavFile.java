import java.io.Closeable;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Writes streamed mono, signed 16-bit little-endian PCM to a WAV file. If no audio was written, close() deletes the
 * file instead of leaving a header-only WAV.
 */
final class WavFile implements Closeable {
    static final int BYTES_PER_SAMPLE = 2;
    private static final int HEADER_SIZE = 44;

    private final String path;
    private final RandomAccessFile file;
    private final int sampleRate;
    private boolean closed;

    WavFile(String path, int sampleRate) throws IOException {
        this.path = path;
        this.sampleRate = sampleRate;
        file = new RandomAccessFile(path, "rw");
        try {
            file.setLength(0);
            file.seek(HEADER_SIZE);
        } catch (IOException e) {
            try {
                file.close();
            } catch (IOException closeError) {
                e.addSuppressed(closeError);
            }
            throw e;
        }
    }

    synchronized void write(byte[] pcm) throws IOException {
        file.write(pcm);
    }

    @Override
    public synchronized void close() throws IOException {
        if (closed) {
            return;
        }
        closed = true;
        try (RandomAccessFile output = file) {
            long dataSize = output.getFilePointer() - HEADER_SIZE;
            if (dataSize == 0) {
                output.close();
                Files.deleteIfExists(Paths.get(path));
                return;
            }
            long riffSize = HEADER_SIZE - 8 + dataSize;
            if (dataSize % BYTES_PER_SAMPLE != 0 || riffSize > 0xFFFF_FFFFL) {
                throw new IOException("PCM data size cannot be represented as a Linear16 WAV: " + dataSize);
            }

            ByteBuffer header = ByteBuffer.allocate(HEADER_SIZE).order(ByteOrder.LITTLE_ENDIAN);
            header.put("RIFF".getBytes(StandardCharsets.US_ASCII)).putInt((int) riffSize);
            header.put("WAVEfmt ".getBytes(StandardCharsets.US_ASCII)).putInt(16);
            header.putShort((short) 1); // PCM
            header.putShort((short) 1); // mono
            header.putInt(sampleRate).putInt(sampleRate * BYTES_PER_SAMPLE);
            header.putShort((short) BYTES_PER_SAMPLE).putShort((short) (8 * BYTES_PER_SAMPLE));
            header.put("data".getBytes(StandardCharsets.US_ASCII)).putInt((int) dataSize);
            output.seek(0);
            output.write(header.array());
        }
    }
}
