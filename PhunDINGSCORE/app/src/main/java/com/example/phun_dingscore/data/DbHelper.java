package com.example.phun_dingscore.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DbHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "phunding_score.db";
    private static final int DB_VERSION = 2;
    public static final String TABLE_SUBJECTS = "subjects";
    public static final String COL_SUBJECT_ID = "_id";
    public static final String COL_SUBJECT_NAME = "name";
    public static final String COL_PASS_MARK = "pass_mark";
    public static final String COL_TARGET_MARK = "target_mark";

    public static final String TABLE_ASSESSMENTS = "assessments";
    public static final String COL_ASSESSMENT_ID = "_id";
    public static final String COL_ASSESSMENT_SUBJECT_ID = "subject_id";
    public static final String COL_ASSESSMENT_NAME = "name";
    public static final String COL_WEIGHT = "weight";
    public static final String COL_COMPLETED = "completed";
    public static final String COL_SCORE = "score";
    public static final String COL_DUE_DATE = "due_date";

    public DbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_SUBJECTS + " (" +
                COL_SUBJECT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_SUBJECT_NAME + " TEXT NOT NULL, " +
                COL_PASS_MARK + " REAL NOT NULL DEFAULT 50, " +
                COL_TARGET_MARK + " REAL)");

        db.execSQL("CREATE TABLE " + TABLE_ASSESSMENTS + " (" +
                COL_ASSESSMENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_ASSESSMENT_SUBJECT_ID + " INTEGER NOT NULL, " +
                COL_ASSESSMENT_NAME + " TEXT NOT NULL, " +
                COL_WEIGHT + " REAL NOT NULL DEFAULT 0, " +
                COL_COMPLETED + " INTEGER NOT NULL DEFAULT 0, " +
                COL_SCORE + " REAL, " +
                COL_DUE_DATE + " INTEGER, " +
                "FOREIGN KEY(" + COL_ASSESSMENT_SUBJECT_ID + ") REFERENCES " +
                TABLE_SUBJECTS + "(" + COL_SUBJECT_ID + ") ON DELETE CASCADE)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS "+ TABLE_ASSESSMENTS);
        db.execSQL("DROP TABLE IF EXISTS "+ TABLE_SUBJECTS);
        onCreate(db);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        db.setForeignKeyConstraintsEnabled(true);
    }
}
