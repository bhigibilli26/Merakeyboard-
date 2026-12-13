package com.example.mykeyboard;

import android.inputmethodservice.InputMethodService;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.InputConnection;
import android.widget.Button;
import android.widget.LinearLayout;

public class MyKeyboardService extends InputMethodService {

    private final String[] rows = {"qwertyuiop", "asdfghjkl", "zxcvbnm"};

    @Override
    public View onCreateInputView() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF222222);

        for (String row : rows) {
            LinearLayout line = new LinearLayout(this);
            for (int i = 0; i < row.length(); i++) {
                final char ch = row.charAt(i);
                line.addView(makeKey(String.valueOf(ch), 1f, v -> typeLetter(ch)));
            }
            root.addView(line);
        }

        LinearLayout bottom = new LinearLayout(this);
        bottom.addView(makeKey("DEL", 1f, v -> {
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) ic.deleteSurroundingText(1, 0);
        }));
        bottom.addView(makeKey("Space", 4f, v -> {
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) ic.commitText(" ", 1);
        }));
        bottom.addView(makeKey(".", 1f, v -> {
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) ic.commitText(".", 1);
        }));
        bottom.addView(makeKey("ENTER", 1.5f, v ->
            sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)));
        root.addView(bottom);
        return root;
    }

    // Har word ka pehla letter capital
    private void typeLetter(char ch) {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        CharSequence prev = ic.getTextBeforeCursor(1, 0);
        boolean wordStart = prev == null || prev.length() == 0
                || Character.isWhitespace(prev.charAt(0));
        char out = wordStart ? Character.toUpperCase(ch) : ch;
        ic.commitText(String.valueOf(out), 1);
    }

    private Button makeKey(String label, float weight, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, weight));
        b.setOnClickListener(l);
        return b;
    }
          }
