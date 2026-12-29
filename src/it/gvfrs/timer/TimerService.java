package it.gvfrs.timer;

import android.accessibilityservice.AccessibilityService;
import android.content.Context;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.TextView;

public class TimerService extends AccessibilityService {
    private static final String TAG="TimerPausa";
    private static TimerService instance;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private WindowManager wm;
    private TextView overlay;
    private boolean warning;
    private final Runnable warn=this::showWarning;
    private final Runnable pause=this::pausePlayback;
    @Override protected void onServiceConnected() {
        super.onServiceConnected(); instance=this; wm=(WindowManager)getSystemService(WINDOW_SERVICE);
        Log.i(TAG,"SERVICE_CONNECTED"); reset();
    }
    static void resetIfRunning() { if (instance != null) instance.reset(); }
    private void reset() {
        handler.removeCallbacks(warn); handler.removeCallbacks(pause); removeWarning();
        int minutes=getSharedPreferences("timer",0).getInt("minutes",60);
        long delay=minutes*60000L;
        handler.postDelayed(warn,delay); Log.i(TAG,"TIMER_RESET delay_ms="+delay);
    }
    @Override protected boolean onKeyEvent(KeyEvent event) {
        if(event.getAction()!=KeyEvent.ACTION_DOWN || event.getRepeatCount()!=0) return false;
        Log.i(TAG,"KEY code="+event.getKeyCode()+" warning="+warning);
        boolean consume=warning; reset(); return consume;
    }
    private void showWarning() {
        AudioManager audio=(AudioManager)getSystemService(Context.AUDIO_SERVICE);
        if(!audio.isMusicActive()) { Log.i(TAG,"NO_ACTIVE_AUDIO"); reset(); return; }
        try {
            overlay=new TextView(this); overlay.setText("Interruzione in corso\nPremi un tasto per continuare");
            overlay.setTextSize(24); overlay.setTextColor(Color.WHITE); overlay.setBackgroundColor(0xe6222222);
            overlay.setPadding(40,25,40,25); overlay.setGravity(Gravity.CENTER);
            WindowManager.LayoutParams p=new WindowManager.LayoutParams(-2,-2,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                PixelFormat.TRANSLUCENT); p.gravity=Gravity.TOP|Gravity.CENTER_HORIZONTAL; p.y=80;
            wm.addView(overlay,p); warning=true; Log.i(TAG,"WARNING_SHOWN"); handler.postDelayed(pause,15000);
        } catch (RuntimeException e) { Log.e(TAG,"WARNING_FAILED",e); removeWarning(); }
    }
    private void pausePlayback() {
        removeWarning();
        AudioManager audio=(AudioManager)getSystemService(Context.AUDIO_SERVICE);
        if(audio.isMusicActive()) {
            long now=android.os.SystemClock.uptimeMillis();
            audio.dispatchMediaKeyEvent(new KeyEvent(now,now,KeyEvent.ACTION_DOWN,KeyEvent.KEYCODE_MEDIA_PAUSE,0));
            audio.dispatchMediaKeyEvent(new KeyEvent(now,now,KeyEvent.ACTION_UP,KeyEvent.KEYCODE_MEDIA_PAUSE,0));
            Log.i(TAG,"PAUSE_DISPATCHED");
        } else Log.i(TAG,"PAUSE_SKIPPED_NO_AUDIO");
    }
    private void removeWarning() { warning=false; if(overlay!=null){ try{wm.removeView(overlay);}catch(IllegalArgumentException ignored){} overlay=null; } }
    @Override public void onAccessibilityEvent(AccessibilityEvent e) {}
    @Override public void onInterrupt() { Log.i(TAG,"SERVICE_INTERRUPTED"); }
    @Override public void onDestroy() { handler.removeCallbacksAndMessages(null); removeWarning(); instance=null; super.onDestroy(); }
}
