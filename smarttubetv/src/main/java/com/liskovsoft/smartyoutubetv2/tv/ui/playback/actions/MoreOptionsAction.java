package com.liskovsoft.smartyoutubetv2.tv.ui.playback.actions;

import android.content.Context;
import androidx.core.content.ContextCompat;
import androidx.leanback.widget.Action;
import com.liskovsoft.smartyoutubetv2.tv.R;

/**
 * Opens the menu with the buttons that aren't visible in the player panel
 */
public class MoreOptionsAction extends Action {
    public MoreOptionsAction(Context context) {
        super(R.id.action_more_options);
        setIcon(ContextCompat.getDrawable(context, R.drawable.lb_ic_more));
        setLabel1(context.getString(R.string.more_options));
    }
}
