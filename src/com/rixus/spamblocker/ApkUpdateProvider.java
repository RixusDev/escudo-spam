package com.rixus.spamblocker;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;

import java.io.File;
import java.io.FileNotFoundException;

/**
 * Minimal, zero-dependency ContentProvider that exposes strictly the single
 * verified update APK inside cacheDir/update/escudo-spam.apk in read-only mode
 * to Android's package installer.
 */
public class ApkUpdateProvider extends ContentProvider {

    public static final String AUTHORITY = "com.rixus.spamblocker.updateprovider";
    public static final Uri CONTENT_URI = Uri.parse("content://" + AUTHORITY + "/escudo-spam.apk");

    @Override
    public boolean onCreate() {
        return true;
    }

    @Override
    public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        if (getContext() == null || !CONTENT_URI.equals(uri)) {
            throw new FileNotFoundException("Invalid update URI");
        }
        File apk = UpdateChecker.getUpdateApkFile(getContext());
        if (!apk.exists() || !apk.isFile()) {
            throw new FileNotFoundException("Update APK not found");
        }
        return ParcelFileDescriptor.open(apk, ParcelFileDescriptor.MODE_READ_ONLY);
    }

    @Override
    public String getType(Uri uri) {
        return "application/vnd.android.package-archive";
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        return null;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        return null;
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        return 0;
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        return 0;
    }
}
