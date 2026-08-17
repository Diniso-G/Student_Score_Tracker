package com.example.phun_dingscore.model;

import android.content.Context;

public class DbHelper {
    private static final String DB_NAME = "phunding_score.db";
    private static final int DB_VERSION = 1;
    public DbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }
}
