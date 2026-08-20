package com.example.phun_dingscore.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.phun_dingscore.model.Assessment;
import com.example.phun_dingscore.model.Subject;

import java.util.ArrayList;
import java.util.List;

public class SubjectRepository {

    private final DbHelper dbHelper;
    private final Context appContext;

    public SubjectRepository(Context context) {
        this.appContext = context.getApplicationContext();
        this.dbHelper = new DbHelper(appContext);
    }
    public long addSubject(Subject subject) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.insert(DbHelper.TABLE_SUBJECTS, null, subjectToValues(subject));
    }

    public void updateSubject(Subject subject) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.update(DbHelper.TABLE_SUBJECTS, subjectToValues(subject), DbHelper.COL_SUBJECT_ID + "=?", new String[]
                {String.valueOf(subject.getId())});
    }

    public void deleteSubject(long subjectId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(DbHelper.TABLE_SUBJECTS,DbHelper.COL_SUBJECT_ID + "=?", new String[]
                {String.valueOf(subjectId)});
    }

    public Subject getSubject(long subjectId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        Cursor c = db.query(DbHelper.TABLE_SUBJECTS, null, DbHelper.COL_SUBJECT_ID + "=?", new String[]
                {String.valueOf(subjectId)}, null, null, null);
        Subject subject = null;
        if (c.moveToFirst()) subject = subjectFromCursor(c);
        c.close();
        return subject;
    }

    public List<Subject> getAllSubjects() {
        List<Subject> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.query(DbHelper.TABLE_SUBJECTS, null, null, null, null, null, DbHelper.COL_SUBJECT_NAME + " ASC");
        while (c.moveToNext()) list.add(subjectFromCursor(c));
        c.close();
        return list;
    }

    private ContentValues subjectToValues(Subject s) {
        ContentValues cv = new ContentValues();
        cv.put(DbHelper.COL_SUBJECT_NAME, s.getName());
        cv.put(DbHelper.COL_PASS_MARK, s.getPassMark());
        if (s.getTargetMark() == null) cv.putNull(DbHelper.COL_TARGET_MARK);
        else cv.put(DbHelper.COL_TARGET_MARK, s.getTargetMark());
        return cv;
    }

    private Subject subjectFromCursor(Cursor c) {
        Subject s = new Subject();
        s.setId(c.getLong(c.getColumnIndexOrThrow(DbHelper.COL_SUBJECT_ID)));
        s.setName(c.getString(c.getColumnIndexOrThrow(DbHelper.COL_SUBJECT_NAME)));
        s.setPassMark(c.getDouble(c.getColumnIndexOrThrow(DbHelper.COL_PASS_MARK)));
        int targetIdx = c.getColumnIndexOrThrow(DbHelper.COL_TARGET_MARK);
        s.setTargetMark(c.isNull(targetIdx) ? null : c.getDouble(targetIdx));
        return s;
    }

    public long addAssessment(Assessment assessment) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        long id = db.insert(DbHelper.TABLE_ASSESSMENTS, null, assessmentToValues(assessment));
        assessment.setId(id);
        return id;
    }

    public void updateAssessment(Assessment assessment) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.update(DbHelper.TABLE_ASSESSMENTS, assessmentToValues(assessment), DbHelper.COL_ASSESSMENT_ID + "=?", new String[]
                {String.valueOf(assessment.getId())});
    }

    public void deleteAssessment(long assessmentId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(DbHelper.TABLE_ASSESSMENTS,DbHelper.COL_ASSESSMENT_ID + "=?", new String[]
                {String.valueOf(assessmentId)});
    }

    public Assessment getAssessment(long assessmentId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        Cursor c = db.query(DbHelper.TABLE_ASSESSMENTS, null, DbHelper.COL_ASSESSMENT_ID + "=?", new String[]
                {String.valueOf(assessmentId)}, null, null, null);
        Assessment assessment = null;
        if (c.moveToFirst()) assessment = assessmentFromCursor(c);
        c.close();
        return assessment;
    }

    public List<Assessment> getAssessmentsForSubject(long subjectId) {
        List<Assessment> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.query(DbHelper.TABLE_ASSESSMENTS, null, DbHelper.COL_ASSESSMENT_SUBJECT_ID + "=?", new String[]{String.valueOf(subjectId)}, null, null, DbHelper.COL_DUE_DATE + " ASC");
        while (c.moveToNext()) list.add(assessmentFromCursor(c));
        c.close();
        return list;
    }

    public List<Assessment> getUpcomingAssessments() {
        List<Assessment> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.query(DbHelper.TABLE_ASSESSMENTS, null, DbHelper.COL_COMPLETED + "=0 AND " + DbHelper.COL_DUE_DATE + " IS NOT NULL",
                null, null, null, DbHelper.COL_DUE_DATE + " ASC");
        while (c.moveToNext()) list.add(assessmentFromCursor(c));
        c.close();
        return list;
    }

    public List<Assessment> getAllPendingAssessmentsWithDueDates() {
        return  getUpcomingAssessments();
    }

    private ContentValues assessmentToValues(Assessment assessment) {
        ContentValues cv = new ContentValues();
        cv.put(DbHelper.COL_ASSESSMENT_SUBJECT_ID, assessment.getSubjectId());
        cv.put(DbHelper.COL_ASSESSMENT_NAME, assessment.getName());
        cv.put(DbHelper.COL_WEIGHT, assessment.getWeight());
        cv.put(DbHelper.COL_COMPLETED, assessment.isCompleted() ? 1 : 0);
        if (assessment.getScore() == null) cv.putNull(DbHelper.COL_SCORE);
        else cv.put(DbHelper.COL_SCORE, assessment.getScore());
        if (assessment.getDueDateMillis() == null) cv.putNull(DbHelper.COL_DUE_DATE);
        else cv.put(DbHelper.COL_DUE_DATE, assessment.getDueDateMillis());
        return cv;
    }

    private Assessment assessmentFromCursor(Cursor c) {
        Assessment assessment = new Assessment();
        assessment.setId(c.getLong(c.getColumnIndexOrThrow(DbHelper.COL_ASSESSMENT_ID)));
        assessment.setSubjectId(c.getLong(c.getColumnIndexOrThrow(DbHelper.COL_ASSESSMENT_SUBJECT_ID)));
        assessment.setName(c.getString(c.getColumnIndexOrThrow(DbHelper.COL_ASSESSMENT_NAME)));
        assessment.setWeight(c.getDouble(c.getColumnIndexOrThrow(DbHelper.COL_WEIGHT)));
        assessment.setCompleted(c.getInt(c.getColumnIndexOrThrow(DbHelper.COL_COMPLETED)) == 1);

        int scordIdx = c.getColumnIndexOrThrow(DbHelper.COL_SCORE);
        assessment.setScore(c.isNull(scordIdx) ? null : c.getDouble(scordIdx));
        int dueIdx = c.getColumnIndexOrThrow(DbHelper.COL_DUE_DATE);
        assessment.setDueDateMillis(c.isNull(dueIdx) ? null : c.getLong(dueIdx));
        return assessment;
    }

}
