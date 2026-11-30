package be.twofold.tinyaudio.core.internal;

public final class ChannelOrder {
    // Standard vorbis order from Vorbis I spec, section 4.3.9
    private static final int[][] ORDER = {
        null,
        {0},
        {0, 1},
        {0, 2, 1},
        {0, 1, 2, 3},
        {0, 2, 1, 3, 4},
        {0, 2, 1, 5, 3, 4},
        {0, 2, 1, 6, 5, 3, 4},
        {0, 2, 1, 7, 5, 6, 3, 4},
    };

    private ChannelOrder() {
    }

    public static int[] identity(int channels) {
        int[] result = new int[channels];
        for (int i = 0; i < result.length; i++) {
            result[i] = i;
        }
        return result;
    }

    public static int[] vorbis(int channels) {
        if (channels >= ORDER.length) {
            return identity(channels);
        }
        return ORDER[channels].clone();
    }
}
