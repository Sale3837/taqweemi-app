package com.taqweemi.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class ReminderReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context ctx, Intent i) {
        Reminders.show(ctx, i.getIntExtra("id", 0), i.getStringExtra("title"), i.getStringExtra("body"), i.getStringExtra("ch"));
    }
}
