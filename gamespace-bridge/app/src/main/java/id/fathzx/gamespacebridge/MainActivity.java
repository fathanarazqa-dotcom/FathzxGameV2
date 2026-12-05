package id.fathzx.gamespacebridge;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private static final String GAME_SPACE =
        "vivogame://game.vivo.com/space/game_space_splash_activity?source_type=10&gs_from_type=6&s_from=space_widget";

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(32, 32, 32, 32);
        root.setBackgroundColor(Color.rgb(13, 17, 28));

        TextView title = new TextView(this);
        title.setText("FATHZX GAME SPACE");
        title.setTextColor(Color.WHITE);
        title.setTextSize(24);
        title.setGravity(Gravity.CENTER);
        root.addView(title, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView desc = new TextView(this);
        desc.setText("Jembatan pintasan menuju Game Space Vivo. Tekan tombol di bawah untuk membuka Game Space.");
        desc.setTextColor(Color.LTGRAY);
        desc.setTextSize(14);
        desc.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams dp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dp.setMargins(0, 20, 0, 28);
        root.addView(desc, dp);

        Button open = new Button(this);
        open.setText("BUKA GAME SPACE");
        open.setOnClickListener(v -> openGameSpace());
        root.addView(open, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        setContentView(root);
    }

    private void openGameSpace() {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(GAME_SPACE));
        try {
            startActivity(intent);
        } catch (Exception e) {
            android.widget.Toast.makeText(this,
                "Game Space tidak dapat dibuka melalui tautan Vivo ini.",
                android.widget.Toast.LENGTH_LONG).show();
        }
    }
}
