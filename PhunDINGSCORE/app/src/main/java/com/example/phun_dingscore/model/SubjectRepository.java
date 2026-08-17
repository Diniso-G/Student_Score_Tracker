package com.example.phun_dingscore.model;

import android.content.Context;

public class SubjectRepository {

    private final DbHelper dbHelper;
    private final Context appContext;

    public SubjectRepository(Context context) {
        this.appContext = context.getApplicationContext();
        this.dbHelper = new DbHelper(appContext);
    }

}
