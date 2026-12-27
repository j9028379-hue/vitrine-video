package com.vitrinevideo.engine.audio;

import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import kotlin.Metadata;
import kotlin.io.CloseableKt;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: TrackRotationStore.kt */
@Metadata(d1 = {"\u0000B\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0002\b\u0005\n\u0002\u0010 \n\u0002\b\u0003\u0018\u00002\u00020\u00012\u00020\u0002B\u0017\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\u0006\u0010\u0005\u001a\u00020\u0006¢\u0006\u0004\b\u0007\u0010\bJ\u0010\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\fH\u0016J \u0010\r\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\f2\u0006\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u000fH\u0016J\u001f\u0010\u0011\u001a\u0004\u0018\u00010\u000f2\u0006\u0010\u0012\u001a\u00020\u00132\u0006\u0010\u0014\u001a\u00020\u0013H\u0016¢\u0006\u0002\u0010\u0015J\u0017\u0010\u0016\u001a\u0004\u0018\u00010\u000f2\u0006\u0010\u0012\u001a\u00020\u0013H\u0016¢\u0006\u0002\u0010\u0017J\u0016\u0010\u0018\u001a\b\u0012\u0004\u0012\u00020\u000f0\u00192\u0006\u0010\u0012\u001a\u00020\u0013H\u0016J \u0010\u001a\u001a\u00020\n2\u0006\u0010\u0012\u001a\u00020\u00132\u0006\u0010\u0014\u001a\u00020\u00132\u0006\u0010\u001b\u001a\u00020\u000fH\u0016¨\u0006\u001c"}, d2 = {"Lcom/vitrinevideo/engine/audio/AndroidSqliteRotationStore;", "Landroid/database/sqlite/SQLiteOpenHelper;", "Lcom/vitrinevideo/engine/audio/RotationPersistence;", "context", "Landroid/content/Context;", "dbFile", "Ljava/io/File;", "<init>", "(Landroid/content/Context;Ljava/io/File;)V", "onCreate", "", "db", "Landroid/database/sqlite/SQLiteDatabase;", "onUpgrade", "oldVersion", "", "newVersion", "findTrackForJob", "profileId", "", "runId", "(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/Integer;", "getLastTrack", "(Ljava/lang/String;)Ljava/lang/Integer;", "getHistory", "", "recordSuccess", "trackNumber", "vitrine-render-engine_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes3.dex */
public final class AndroidSqliteRotationStore extends SQLiteOpenHelper implements RotationPersistence {
    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Intrinsics.checkNotNullParameter(db, "db");
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public AndroidSqliteRotationStore(Context context, File dbFile) {
        super(context, dbFile.getAbsolutePath(), (SQLiteDatabase.CursorFactory) null, 1);
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(dbFile, "dbFile");
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onCreate(SQLiteDatabase db) throws SQLException {
        Intrinsics.checkNotNullParameter(db, "db");
        db.execSQL("CREATE TABLE IF NOT EXISTS livraisons (\n    seq INTEGER PRIMARY KEY AUTOINCREMENT,\n    profil TEXT NOT NULL,\n    job TEXT NOT NULL UNIQUE,\n    piste INTEGER NOT NULL,\n    horodatage INTEGER NOT NULL\n)");
    }

    @Override // com.vitrinevideo.engine.audio.RotationPersistence
    public Integer findTrackForJob(String profileId, String runId) throws IOException {
        Intrinsics.checkNotNullParameter(profileId, "profileId");
        Intrinsics.checkNotNullParameter(runId, "runId");
        Cursor cursorRawQuery = getWritableDatabase().rawQuery("SELECT piste FROM livraisons WHERE profil = ? AND job = ? LIMIT 1", new String[]{profileId, runId});
        try {
            Cursor cursor = cursorRawQuery;
            Integer numValueOf = cursor.moveToFirst() ? Integer.valueOf(cursor.getInt(0)) : null;
            CloseableKt.closeFinally(cursorRawQuery, null);
            return numValueOf;
        } finally {
        }
    }

    @Override // com.vitrinevideo.engine.audio.RotationPersistence
    public Integer getLastTrack(String profileId) throws IOException {
        Intrinsics.checkNotNullParameter(profileId, "profileId");
        Cursor cursorRawQuery = getWritableDatabase().rawQuery("SELECT piste FROM livraisons WHERE profil = ? ORDER BY seq DESC LIMIT 1", new String[]{profileId});
        try {
            Cursor cursor = cursorRawQuery;
            Integer numValueOf = cursor.moveToFirst() ? Integer.valueOf(cursor.getInt(0)) : null;
            CloseableKt.closeFinally(cursorRawQuery, null);
            return numValueOf;
        } finally {
        }
    }

    @Override // com.vitrinevideo.engine.audio.RotationPersistence
    public List<Integer> getHistory(String profileId) throws IOException {
        Intrinsics.checkNotNullParameter(profileId, "profileId");
        Cursor cursorRawQuery = getWritableDatabase().rawQuery("SELECT piste FROM livraisons WHERE profil = ? ORDER BY seq ASC", new String[]{profileId});
        try {
            Cursor cursor = cursorRawQuery;
            ArrayList arrayList = new ArrayList();
            while (cursor.moveToNext()) {
                arrayList.add(Integer.valueOf(cursor.getInt(0)));
            }
            CloseableKt.closeFinally(cursorRawQuery, null);
            return arrayList;
        } finally {
        }
    }

    @Override // com.vitrinevideo.engine.audio.RotationPersistence
    public void recordSuccess(String profileId, String runId, int trackNumber) {
        Intrinsics.checkNotNullParameter(profileId, "profileId");
        Intrinsics.checkNotNullParameter(runId, "runId");
        SQLiteDatabase writableDatabase = getWritableDatabase();
        writableDatabase.beginTransactionNonExclusive();
        try {
            writableDatabase.execSQL("INSERT OR IGNORE INTO livraisons(profil, job, piste, horodatage) VALUES(?, ?, ?, ?)", new Object[]{profileId, runId, Integer.valueOf(trackNumber), Long.valueOf(System.currentTimeMillis())});
            writableDatabase.setTransactionSuccessful();
        } finally {
            writableDatabase.endTransaction();
        }
    }
}
