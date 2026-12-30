package community.plexreliability.extension;

/** Small Android-independent core. Input is untouched unless a reviewed seek-confirm sequence matches. */
public final class SeekConfirmState {
    private boolean pending, confirmed;
    private int keyCode, deviceId;
    private long down;
    public synchronized boolean onKey(int key, int action, long downTime, long now,
                                      int repeat, int device, boolean canceled) {
        boolean select = key==23 || key==66 || key==160;
        if (!select || canceled || repeat!=0 || now<downTime || now-downTime>250) {
            pending=false; confirmed=false; return false;
        }
        if (action==0) {
            pending=true; confirmed=false; keyCode=key; deviceId=device; down=downTime;
            return false;
        }
        boolean consume = action==1 && pending && confirmed && keyCode==key &&
            deviceId==device && down==downTime;
        pending=false; confirmed=false;
        return consume;
    }
    public synchronized void onSeek(long now) {
        if(pending && now>=down && now-down<=250) confirmed=true;
        else { pending=false; confirmed=false; }
    }
}
