package com.example.mykeyboard;

import android.inputmethodservice.InputMethodService;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.InputConnection;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;

public class MyKeyboardService extends InputMethodService {

    private final String[] rows = {"qwertyuiop", "asdfghjkl", "zxcvbnm"};

    private final String[] emojis = {
        "😀","😃","😄","😁","😆","😅","😂","🤣",
        "😊","😇","🙂","😉","😍","🥰","😘","😋",
        "😎","🤩","🥳","😏","😒","😞","😔","😢",
        "😭","😤","😡","🤬","😱","😨","🤔","🙄",
        "😴","🤗","🤭","😬","🥺","😳","🤯","😜",
        "👍","👎","👏","🙌","🙏","💪","👌","✌️",
        "🤝","👋","🤞","👀","❤️","💔","💕","💖",
        "🔥","✨","🎉","🎂","💯","✅","❌","⭐",
        "🌹","🌙","☀️","🌈","🍕","🍔","☕","🎵"
    };

    private LinearLayout container;

    @Override
    public View onCreateInputView() {
        container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setBackgroundColor(0xFF222222);
        showLetters();
        return container;
    }

    private void showLetters() {
        container.removeAllViews();

        for (String row : rows) {
            LinearLayout line = new LinearLayout(this);
            for (int i = 0; i < row.length(); i++) {
                final char ch = row.charAt(i);
                line.addView(makeKey(String.valueOf(ch), 1f, v -> typeLetter(ch)));
            }
            container.addView(line);
        }

        LinearLayout bottom = new LinearLayout(this);
        bottom.addView(makeKey("😀", 1f, v -> showEmoji()));
        bottom.addView(makeKey(",", 1f, v -> typeText(",")));
        bottom.addView(makeKey("Space", 3f, v -> typeText(" ")));
        bottom.addView(makeKey(".", 1f, v -> typeText(".")));
        bottom.addView(makeKey("DEL", 1f, v -> sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)));
        bottom.addView(makeKey("ENTER", 1.5f, v -> sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)));
        container.addView(bottom);
    }

    private void showEmoji() {
        container.removeAllViews();

        ScrollView scroll = new ScrollView(this);
        int h = (int) (220 * getResources().getDisplayMetrics().density);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, h));

        LinearLayout grid = new LinearLayout(this);
        grid.setOrientation(LinearLayout.VERTICAL);

        int perRow = 8;
        for (int start = 0; start < emojis.length; start += perRow) {
            LinearLayout line = new LinearLayout(this);
            for (int i = start; i < start + perRow && i < emojis.length; i++) {
                final String e = emojis[i];
                Button b = makeKey(e, 1f, v -> typeText(e));
                b.setTextSize(22);
                b.setPadding(0, 0, 0, 0);
                line.addView(b);
            }
            grid.addView(line);
        }
        scroll.addView(grid);
        container.addView(scroll);

        LinearLayout bottom = new LinearLayout(this);
        bottom.addView(makeKey("ABC", 1.5f, v -> showLetters()));
        bottom.addView(makeKey("Space", 3f, v -> typeText(" ")));
        bottom.addView(makeKey("DEL", 1.5f, v -> sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)));
        container.addView(bottom);
    }

    private void typeText(String s) {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) ic.commitText(s, 1);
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
