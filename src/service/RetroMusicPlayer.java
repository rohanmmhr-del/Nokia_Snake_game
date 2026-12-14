package service;

import javax.sound.midi.MidiChannel;
import javax.sound.midi.MidiSystem;
import javax.sound.midi.Synthesizer;

public class RetroMusicPlayer {
    private Synthesizer synth;
    private MidiChannel channel;
    private volatile boolean playing;
    private Thread musicThread;
    private int selectedTrack;

    // Original short chiptune patterns, generated with Java's built-in MIDI synthesizer.
    private final int[][] tracks = {
        {60, 64, 67, 72, 67, 64, 62, 65, 69, 74, 69, 65},
        {48, 55, 60, 64, 67, 64, 60, 55, 50, 57, 62, 65},
        {72, 71, 67, 64, 67, 71, 74, 72, 67, 64, 62, 60},
        {55, 58, 62, 67, 70, 67, 62, 58, 53, 57, 60, 65},
        {60, 67, 72, 76, 79, 76, 72, 67, 62, 69, 74, 77}
    };

    private final int[] tempos = {170, 135, 110, 145, 95};

    public synchronized void play(int trackIndex) {
        stop();
        selectedTrack = Math.max(0, Math.min(4, trackIndex));
        try {
            synth = MidiSystem.getSynthesizer();
            synth.open();
            channel = synth.getChannels()[0];
            if (channel == null) return;
            channel.programChange(80);
            playing = true;
            musicThread = new Thread(() -> {
                int[] notes = tracks[selectedTrack];
                while (playing) {
                    for (int note : notes) {
                        if (!playing) break;
                        channel.noteOn(note, 65);
                        try { Thread.sleep(tempos[selectedTrack]); }
                        catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
                        channel.noteOff(note);
                    }
                }
            }, "Retro-Music");
            musicThread.setDaemon(true);
            musicThread.start();
        } catch (Exception ex) {
            stop();
        }
    }

    public synchronized void stop() {
        playing = false;
        if (channel != null) channel.allNotesOff();
        if (synth != null && synth.isOpen()) synth.close();
        channel = null;
        synth = null;
    }
}
