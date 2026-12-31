package com.oasis.jak;

import android.database.Cursor;
import android.database.MatrixCursor;
import android.os.CancellationSignal;
import android.os.ParcelFileDescriptor;
import android.provider.DocumentsContract.Document;
import android.provider.DocumentsContract.Root;
import android.provider.DocumentsProvider;
import android.webkit.MimeTypeMap;
import java.io.File;
import java.io.FileNotFoundException;

/** The Android form of the PC launcher's "Open ... Folder" buttons (his order 2026-12-30: every setting must work, "there own andoird verison").
 *  A phone app's own folder cannot be opened by a file manager; Android's answer is a documents provider: the app's files folder then shows in the
 *  system Files app as a place of its own ("Jak"), where he can look, copy files in (his disc image, background videos, texture packs) and take them out.
 *  No storage permission is needed, and only the system's Files app may ask (MANAGE_DOCUMENTS). A document's id is its path under the files folder. */
public class FilesProvider extends DocumentsProvider {
    private static final String[] ROOT = { Root.COLUMN_ROOT_ID, Root.COLUMN_FLAGS, Root.COLUMN_ICON, Root.COLUMN_TITLE, Root.COLUMN_DOCUMENT_ID, Root.COLUMN_AVAILABLE_BYTES };
    private static final String[] DOC = { Document.COLUMN_DOCUMENT_ID, Document.COLUMN_MIME_TYPE, Document.COLUMN_DISPLAY_NAME, Document.COLUMN_LAST_MODIFIED, Document.COLUMN_FLAGS, Document.COLUMN_SIZE };
    private File base() { return getContext().getFilesDir(); }
    private File file(String id) throws FileNotFoundException {
        try {
            File f = "root".equals(id) ? base() : new File(base(), id);
            String b = base().getCanonicalPath(), c = f.getCanonicalPath();
            if (!c.equals(b) && !c.startsWith(b + File.separator)) throw new FileNotFoundException(id);  // never outside the app's own folder
            return f;
        } catch (java.io.IOException e) { throw new FileNotFoundException(id); }
    }
    private String id(File f) { String b = base().getPath(), p = f.getPath(); return p.equals(b) ? "root" : p.substring(b.length() + 1); }
    private static String type(File f) {
        if (f.isDirectory()) return Document.MIME_TYPE_DIR;
        int i = f.getName().lastIndexOf('.');
        String t = i < 0 ? null : MimeTypeMap.getSingleton().getMimeTypeFromExtension(f.getName().substring(i + 1).toLowerCase());
        return t == null ? "application/octet-stream" : t;
    }
    private void row(MatrixCursor c, File f) {
        int flags = f.isDirectory() ? Document.FLAG_DIR_SUPPORTS_CREATE : Document.FLAG_SUPPORTS_WRITE;
        if (!f.equals(base())) flags |= Document.FLAG_SUPPORTS_DELETE | Document.FLAG_SUPPORTS_RENAME;
        c.newRow().add(id(f)).add(type(f)).add(f.equals(base()) ? "Jak" : f.getName()).add(f.lastModified()).add(flags).add(f.length());
    }
    @Override public boolean onCreate() { return true; }
    @Override public Cursor queryRoots(String[] p) {
        MatrixCursor c = new MatrixCursor(p != null ? p : ROOT);
        c.newRow().add(Root.COLUMN_ROOT_ID, "jak").add(Root.COLUMN_FLAGS, Root.FLAG_SUPPORTS_CREATE | Root.FLAG_SUPPORTS_IS_CHILD | Root.FLAG_LOCAL_ONLY)
            .add(Root.COLUMN_ICON, getContext().getApplicationInfo().icon).add(Root.COLUMN_TITLE, getContext().getString(getContext().getApplicationInfo().labelRes))
            .add(Root.COLUMN_DOCUMENT_ID, "root").add(Root.COLUMN_AVAILABLE_BYTES, base().getFreeSpace());
        return c;
    }
    @Override public Cursor queryDocument(String id, String[] p) throws FileNotFoundException { MatrixCursor c = new MatrixCursor(p != null ? p : DOC); row(c, file(id)); return c; }
    @Override public Cursor queryChildDocuments(String parent, String[] p, String sort) throws FileNotFoundException {
        MatrixCursor c = new MatrixCursor(p != null ? p : DOC);
        File[] l = file(parent).listFiles();
        if (l != null) for (File f : l) row(c, f);
        return c;
    }
    @Override public boolean isChildDocument(String parent, String id) { try { return file(id).getCanonicalPath().startsWith(file(parent).getCanonicalPath()); } catch (Exception e) { return false; } }
    @Override public ParcelFileDescriptor openDocument(String id, String mode, CancellationSignal s) throws FileNotFoundException { return ParcelFileDescriptor.open(file(id), ParcelFileDescriptor.parseMode(mode)); }
    @Override public String createDocument(String parent, String mime, String name) throws FileNotFoundException {
        File f = new File(file(parent), new File(name).getName());
        try { if (Document.MIME_TYPE_DIR.equals(mime)) { if (!f.mkdir()) throw new FileNotFoundException(name); } else if (!f.createNewFile()) throw new FileNotFoundException(name); }
        catch (java.io.IOException e) { throw new FileNotFoundException(name); }
        return id(f);
    }
    @Override public String renameDocument(String id, String name) throws FileNotFoundException {
        File f = file(id), t = new File(f.getParentFile(), new File(name).getName());
        if (f.equals(base()) || !f.renameTo(t)) throw new FileNotFoundException(id);
        return id(t);
    }
    private static boolean wipe(File f) { File[] l = f.listFiles(); if (l != null) for (File x : l) wipe(x); return f.delete(); }
    @Override public void deleteDocument(String id) throws FileNotFoundException { File f = file(id); if (f.equals(base()) || !wipe(f)) throw new FileNotFoundException(id); }
    @Override public String getDocumentType(String id) throws FileNotFoundException { return type(file(id)); }
}
