package be.twofold.tinyaudio.vorbis;

import be.twofold.tinyaudio.core.AudioInfo;
import be.twofold.tinyaudio.core.internal.BlockAudioDecoder;
import be.twofold.tinyaudio.core.internal.ChannelOrder;
import be.twofold.tinyaudio.core.internal.Packet;
import be.twofold.tinyaudio.core.internal.PacketSource;
import be.twofold.tinyaudio.ogg.internal.OggTrim;
import be.twofold.tinyaudio.vorbis.internal.Identification;
import be.twofold.tinyaudio.vorbis.internal.Setup;
import be.twofold.tinyaudio.vorbis.internal.VorbisDecoder;

import java.io.IOException;
import java.util.Objects;

final class VorbisAudioDecoder extends BlockAudioDecoder {
    private final PacketSource packets;
    private final Identification identification;
    private final VorbisDecoder decoder;
    private final OggTrim oggTrim = new OggTrim();

    VorbisAudioDecoder(PacketSource packets, Identification identification, Setup setup) {
        super(identification.channels(), identification.blockSize1(), ChannelOrder.vorbis(identification.channels()));
        this.packets = Objects.requireNonNull(packets);
        this.identification = Objects.requireNonNull(identification);
        this.decoder = new VorbisDecoder(identification, setup);
    }

    @Override
    public AudioInfo info() {
        return new AudioInfo(
            "ogg", "vorbis", "ogg",
            identification.sampleRate(),
            identification.channels(),
            -1 // vorbis has it at the end of the stream
        );
    }

    @Override
    protected int decodeBlock(float[][] pcm) throws IOException {
        Packet packet = packets.next();
        if (packet == null) {
            return -1;
        }

        byte[] data = packet.data();
        int frames = decoder.decodeBlock(data, 0, data.length, pcm);

        oggTrim.update(packet, frames);
        int start = oggTrim.start();
        int count = oggTrim.count();
        if (start > 0) {
            for (int ch = 0; ch < identification.channels(); ch++) {
                System.arraycopy(pcm[ch], start, pcm[ch], 0, count);
            }
        }
        return count;
    }

    @Override
    public void close() throws IOException {
        packets.close();
    }
}
