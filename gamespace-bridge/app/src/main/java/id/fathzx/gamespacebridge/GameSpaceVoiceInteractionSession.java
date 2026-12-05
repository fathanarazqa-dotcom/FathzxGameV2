package id.fathzx.gamespacebridge;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.service.voice.VoiceInteractionSession;

public final class GameSpaceVoiceInteractionSession extends VoiceInteractionSession {
    public GameSpaceVoiceInteractionSession(android.content.Context context) {
        super(context);
    }

    @Override
    public void onShow(Bundle args, int showFlags) {
        super.onShow(args, showFlags);
        Intent intent = new Intent(Intent.ACTION_VIEW,
                Uri.parse("vivogame://game.vivo.com/space/game_space_splash_activity?source_type=10&gs_from_type=6&s_from=space_widget"));
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            getContext().startActivity(intent);
        } catch (RuntimeException ignored) {
            // The Vivo Game Space deep link may be unavailable on some firmware builds.
        } finally {
            finish();
        }
    }
}
