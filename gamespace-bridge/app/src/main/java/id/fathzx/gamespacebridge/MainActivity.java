package id.fathzx.gamespacebridge;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

public final class MainActivity extends Activity {
    private static final Uri GAME_SPACE_URI = Uri.parse(
        "vivogame://game.vivo.com/space/game_space_splash_activity?source_type=10&gs_from_type=6&s_from=space_widget"
    );

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        openGameSpace();
    }

    private void openGameSpace() {
        Intent intent = new Intent(Intent.ACTION_VIEW, GAME_SPACE_URI);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException | SecurityException e) {
            Toast.makeText(this,
                "Game Space Vivo tidak dapat dibuka otomatis di firmware ini.",
                Toast.LENGTH_LONG).show();
        } finally {
            finish();
        }
    }
}
