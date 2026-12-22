package com.example.lostandfound;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DBHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "lostfound.db";
    private static final int DB_VERSION = 2;

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        // Create existing items table
        db.execSQL("CREATE TABLE items (id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT, description TEXT, category TEXT, type TEXT, location TEXT, "
                + "date TEXT, time TEXT, image_path TEXT, posted_by TEXT, contact TEXT, status TEXT)");

        // Create new claims table
        createClaimsTable(db);
    }
    private void createClaimsTable(SQLiteDatabase db) {

        db.execSQL("CREATE TABLE IF NOT EXISTS claims (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "item_id INTEGER NOT NULL, " +
                "claimant_email TEXT NOT NULL, " +
                "reason TEXT NOT NULL, " +
                "status TEXT DEFAULT 'Pending', " +
                "requested_at TEXT, " +
                "admin_note TEXT, " +
                "FOREIGN KEY(item_id) REFERENCES items(id) ON DELETE CASCADE)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {

        if (oldV < 2) {
            createClaimsTable(db);
        }
    }
    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }


    public long addItem(Item i) {
        ContentValues v = new ContentValues();
        v.put("name", i.name);
        v.put("description", i.description);
        v.put("category", i.category);
        v.put("type", i.type);
        v.put("location", i.location);
        v.put("date", i.date);
        v.put("time", i.time);
        v.put("image_path", i.imagePath);
        v.put("posted_by", i.postedBy);
        v.put("contact", i.contact);
        v.put("status", "Active");
        return getWritableDatabase().insert("items", null, v);
    }

    public List<Item> getItems(String query, String type) {
        List<Item> list = new ArrayList<>();
        StringBuilder where = new StringBuilder("1=1");
        List<String> args = new ArrayList<>();
        if (!"All".equals(type)) {
            where.append(" AND type=?");
            args.add(type);
        }
        if (query != null && !query.isEmpty()) {
            where.append(" AND (name LIKE ? OR category LIKE ? OR location LIKE ? OR description LIKE ?)");
            String q = "%" + query + "%";
            for (int k = 0; k < 4; k++) args.add(q);
        }
        Cursor c = getReadableDatabase().query("items", null, where.toString(),
                args.toArray(new String[0]), null, null, "id DESC");
        while (c.moveToNext()) list.add(fromCursor(c));
        c.close();
        return list;
    }

    public Item getItem(int id) {
        Cursor c = getReadableDatabase().query("items", null, "id=?",
                new String[]{String.valueOf(id)}, null, null, null);
        Item item = c.moveToFirst() ? fromCursor(c) : null;
        c.close();
        return item;
    }

    public void markReturned(int id) {
        ContentValues v = new ContentValues();
        v.put("status", "Returned");
        getWritableDatabase().update("items", v, "id=?", new String[]{String.valueOf(id)});
    }

    public void deleteItem(int id) {
        getWritableDatabase().delete("items", "id=?", new String[]{String.valueOf(id)});
    }

    /** Pass null for type or status to ignore that filter. */
    public int count(String type, String status) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM items WHERE 1=1");
        List<String> args = new ArrayList<>();
        if (type != null) { sql.append(" AND type=?"); args.add(type); }
        if (status != null) { sql.append(" AND status=?"); args.add(status); }
        Cursor c = getReadableDatabase().rawQuery(sql.toString(), args.toArray(new String[0]));
        c.moveToFirst();
        int n = c.getInt(0);
        c.close();
        return n;
    }

    private Item fromCursor(Cursor c) {
        Item i = new Item();
        i.id = c.getInt(c.getColumnIndexOrThrow("id"));
        i.name = c.getString(c.getColumnIndexOrThrow("name"));
        i.description = c.getString(c.getColumnIndexOrThrow("description"));
        i.category = c.getString(c.getColumnIndexOrThrow("category"));
        i.type = c.getString(c.getColumnIndexOrThrow("type"));
        i.location = c.getString(c.getColumnIndexOrThrow("location"));
        i.date = c.getString(c.getColumnIndexOrThrow("date"));
        i.time = c.getString(c.getColumnIndexOrThrow("time"));
        i.imagePath = c.getString(c.getColumnIndexOrThrow("image_path"));
        i.postedBy = c.getString(c.getColumnIndexOrThrow("posted_by"));
        i.contact = c.getString(c.getColumnIndexOrThrow("contact"));
        i.status = c.getString(c.getColumnIndexOrThrow("status"));
        return i;
    }

    // 1. Submit a new claim request
    public long submitClaim(Claim claim) {

        ContentValues values = new ContentValues();

        values.put("item_id", claim.itemId);
        values.put("claimant_email", claim.claimantEmail);
        values.put("reason", claim.reason);
        values.put("status", "Pending");

        String dateTime = new java.text.SimpleDateFormat(
                "dd/MM/yyyy HH:mm",
                java.util.Locale.getDefault()
        ).format(new java.util.Date());

        values.put("requested_at", dateTime);

        return getWritableDatabase().insert("claims", null, values);
    }


    // 2. Retrieve all claim requests
    public List<Claim> getClaims() {

        List<Claim> claims = new ArrayList<>();

        Cursor cursor = getReadableDatabase().query(
                "claims",
                null,
                null,
                null,
                null,
                null,
                "id DESC"
        );

        while (cursor.moveToNext()) {

            Claim claim = new Claim();

            claim.id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
            claim.itemId = cursor.getInt(cursor.getColumnIndexOrThrow("item_id"));
            claim.claimantEmail = cursor.getString(
                    cursor.getColumnIndexOrThrow("claimant_email"));

            claim.reason = cursor.getString(
                    cursor.getColumnIndexOrThrow("reason"));

            claim.status = cursor.getString(
                    cursor.getColumnIndexOrThrow("status"));

            claim.requestedAt = cursor.getString(
                    cursor.getColumnIndexOrThrow("requested_at"));

            claim.adminNote = cursor.getString(
                    cursor.getColumnIndexOrThrow("admin_note"));

            claims.add(claim);
        }

        cursor.close();

        return claims;
    }


    // 3. Admin approves or rejects a claim
    public int updateClaimStatus(int claimId, String status, String adminNote) {

        ContentValues values = new ContentValues();

        values.put("status", status);
        values.put("admin_note", adminNote);

        return getWritableDatabase().update(
                "claims",
                values,
                "id=?",
                new String[]{String.valueOf(claimId)}
        );
    }

}
