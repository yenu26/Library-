package com.s92076568.library;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "LibraryApp.db";
    private static final int DATABASE_VERSION = 4; // Increased version due to structure change

    // Users table
    private static final String TABLE_USERS = "users";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_USERNAME = "username";
    private static final String COLUMN_EMAIL = "email";
    private static final String COLUMN_PHONE = "phone";
    private static final String COLUMN_PASSWORD = "password";
    private static final String COLUMN_LOCATION = "location";

    // Books table
    private static final String TABLE_BOOKS = "books";
    private static final String COLUMN_BOOK_ID = "book_id";
    private static final String COLUMN_BOOK_NAME = "book_name";
    private static final String COLUMN_AUTHOR = "author";
    private static final String COLUMN_QUANTITY = "quantity";

    // Cart table
    private static final String TABLE_CART = "cart";
    private static final String COLUMN_CART_ID = "cart_id";
    private static final String COLUMN_USER_ID = "user_id";
    private static final String COLUMN_DATE_ADDED = "date_added";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createUsersTable = "CREATE TABLE " + TABLE_USERS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_USERNAME + " TEXT, " +
                COLUMN_EMAIL + " TEXT UNIQUE, " +
                COLUMN_PHONE + " TEXT, " +
                COLUMN_PASSWORD + " TEXT, " +
                COLUMN_LOCATION + " TEXT)";
        db.execSQL(createUsersTable);

        String createBooksTable = "CREATE TABLE " + TABLE_BOOKS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_BOOK_ID + " TEXT UNIQUE, " +
                COLUMN_BOOK_NAME + " TEXT, " +
                COLUMN_AUTHOR + " TEXT, " +
                COLUMN_QUANTITY + " TEXT)";
        db.execSQL(createBooksTable);

        String createCartTable = "CREATE TABLE " + TABLE_CART + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_CART_ID + " TEXT UNIQUE, " +
                COLUMN_BOOK_ID + " TEXT, " +
                COLUMN_BOOK_NAME + " TEXT, " +
                COLUMN_AUTHOR + " TEXT, " +
                COLUMN_USER_ID + " TEXT, " +
                COLUMN_DATE_ADDED + " TEXT, " +
                "FOREIGN KEY(" + COLUMN_BOOK_ID + ") REFERENCES " + TABLE_BOOKS + "(" + COLUMN_BOOK_ID + "))";
        db.execSQL(createCartTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CART);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BOOKS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    // ===== User Methods =====

    public boolean insertUser(String username, String email, String phone, String password, String location) {
        SQLiteDatabase db = this.getWritableDatabase();

        if (checkUserExists(email)) return false;

        ContentValues values = new ContentValues();
        values.put(COLUMN_USERNAME, username);
        values.put(COLUMN_EMAIL, email);
        values.put(COLUMN_PHONE, phone);
        values.put(COLUMN_PASSWORD, password);
        values.put(COLUMN_LOCATION, location);

        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    public boolean checkUserExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_ID},
                COLUMN_EMAIL + " = ?", new String[]{email},
                null, null, null);
        boolean exists = (cursor.getCount() > 0);
        cursor.close();
        return exists;
    }

    public boolean validateUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS,
                new String[]{COLUMN_ID},
                COLUMN_EMAIL + "=? AND " + COLUMN_PASSWORD + "=?",
                new String[]{email, password},
                null, null, null);
        boolean valid = (cursor.getCount() > 0);
        cursor.close();
        return valid;
    }

    // ===== Book Methods =====

    public boolean insertBook(Book book) {
        SQLiteDatabase db = this.getWritableDatabase();
        if (checkBookExists(book.getBookId())) return false;

        ContentValues values = new ContentValues();
        values.put(COLUMN_BOOK_ID, book.getBookId());
        values.put(COLUMN_BOOK_NAME, book.getBookName());
        values.put(COLUMN_AUTHOR, book.getAuthor());
        values.put(COLUMN_QUANTITY, book.getQuantity());

        long result = db.insert(TABLE_BOOKS, null, values);
        return result != -1;
    }

    public boolean checkBookExists(String bookId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_BOOKS, new String[]{"id"},
                COLUMN_BOOK_ID + " = ?", new String[]{bookId},
                null, null, null);
        boolean exists = (cursor.getCount() > 0);
        cursor.close();
        return exists;
    }

    public List<Book> getAllBooks() {
        List<Book> books = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_BOOKS, null);

        if (cursor.moveToFirst()) {
            do {
                Book book = new Book(
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BOOK_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BOOK_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_AUTHOR)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_QUANTITY))
                );
                books.add(book);
            } while (cursor.moveToNext());
        }

        cursor.close();
        return books;
    }

    public Book getBookById(String bookId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_BOOKS, null,
                COLUMN_BOOK_ID + " = ?", new String[]{bookId},
                null, null, null);

        if (cursor.moveToFirst()) {
            Book book = new Book(
                    bookId,
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BOOK_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_AUTHOR)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_QUANTITY))
            );
            cursor.close();
            return book;
        }

        cursor.close();
        return null;
    }

    public boolean updateBook(Book book) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_BOOK_NAME, book.getBookName());
        values.put(COLUMN_AUTHOR, book.getAuthor());
        values.put(COLUMN_QUANTITY, book.getQuantity());

        int result = db.update(TABLE_BOOKS, values, COLUMN_BOOK_ID + " = ?", new String[]{book.getBookId()});
        return result > 0;
    }

    public boolean deleteBook(String bookId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_BOOKS, COLUMN_BOOK_ID + " = ?", new String[]{bookId});
        return result > 0;
    }

    public List<Book> searchBooks(String query) {
        List<Book> books = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String sql = "SELECT * FROM " + TABLE_BOOKS + " WHERE " +
                COLUMN_BOOK_NAME + " LIKE ? OR " + COLUMN_AUTHOR + " LIKE ?";
        String pattern = "%" + query + "%";

        Cursor cursor = db.rawQuery(sql, new String[]{pattern, pattern});

        if (cursor.moveToFirst()) {
            do {
                Book book = new Book(
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BOOK_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BOOK_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_AUTHOR)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_QUANTITY))
                );
                books.add(book);
            } while (cursor.moveToNext());
        }

        cursor.close();
        return books;
    }

    public int getTotalBooksCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_BOOKS, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    // ===== Cart Methods =====

    public boolean addBookToCart(CartItem item) {
        SQLiteDatabase db = this.getWritableDatabase();

        try {
            db.beginTransaction();

            Book book = getBookById(item.getBookId());
            if (book == null || Integer.parseInt(book.getQuantity()) <= 0 || isBookInUserCart(item.getBookId(), item.getUserId())) {
                return false;
            }

            ContentValues cartValues = new ContentValues();
            cartValues.put(COLUMN_CART_ID, item.getCartItemId());
            cartValues.put(COLUMN_BOOK_ID, item.getBookId());
            cartValues.put(COLUMN_BOOK_NAME, item.getBookName());
            cartValues.put(COLUMN_AUTHOR, item.getAuthor());
            cartValues.put(COLUMN_USER_ID, item.getUserId());
            cartValues.put(COLUMN_DATE_ADDED, new Date().toString());

            long result = db.insert(TABLE_CART, null, cartValues);
            if (result == -1) return false;

            int newQty = Integer.parseInt(book.getQuantity()) - 1;
            ContentValues bookValues = new ContentValues();
            bookValues.put(COLUMN_QUANTITY, String.valueOf(newQty));
            db.update(TABLE_BOOKS, bookValues, COLUMN_BOOK_ID + " = ?", new String[]{item.getBookId()});

            db.setTransactionSuccessful();
            return true;
        } finally {
            db.endTransaction();
        }
    }

    public boolean isBookInUserCart(String bookId, String userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_CART, new String[]{"id"},
                COLUMN_BOOK_ID + " = ? AND " + COLUMN_USER_ID + " = ?",
                new String[]{bookId, userId}, null, null, null);
        boolean exists = (cursor.getCount() > 0);
        cursor.close();
        return exists;
    }

    public List<CartItem> getCartItems(String userId) {
        List<CartItem> cartItems = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_CART, null, COLUMN_USER_ID + " = ?",
                new String[]{userId}, null, null, COLUMN_DATE_ADDED + " DESC");

        if (cursor.moveToFirst()) {
            do {
                CartItem item = new CartItem();
                item.setCartItemId(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CART_ID)));
                item.setBookId(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BOOK_ID)));
                item.setBookName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BOOK_NAME)));
                item.setAuthor(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_AUTHOR)));
                item.setUserId(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)));
                // Image URI removed
                item.setImageUri(null);

                cartItems.add(item);
            } while (cursor.moveToNext());
        }

        cursor.close();
        return cartItems;
    }

    public boolean removeFromCart(String cartItemId) {
        SQLiteDatabase db = this.getWritableDatabase();

        try {
            db.beginTransaction();

            Cursor cursor = db.query(TABLE_CART, null, COLUMN_CART_ID + " = ?", new String[]{cartItemId}, null, null, null);
            if (!cursor.moveToFirst()) {
                cursor.close();
                return false;
            }

            String bookId = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BOOK_ID));
            cursor.close();

            int delete = db.delete(TABLE_CART, COLUMN_CART_ID + " = ?", new String[]{cartItemId});
            if (delete <= 0) return false;

            Book book = getBookById(bookId);
            if (book != null) {
                int newQty = Integer.parseInt(book.getQuantity()) + 1;
                ContentValues values = new ContentValues();
                values.put(COLUMN_QUANTITY, String.valueOf(newQty));
                db.update(TABLE_BOOKS, values, COLUMN_BOOK_ID + " = ?", new String[]{bookId});
            }

            db.setTransactionSuccessful();
            return true;
        } finally {
            db.endTransaction();
        }
    }

    public int getCartItemsCount(String userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_CART + " WHERE " + COLUMN_USER_ID + " = ?", new String[]{userId});
        int count = 0;
        if (cursor.moveToFirst()) count = cursor.getInt(0);
        cursor.close();
        return count;
    }

    public boolean clearUserCart(String userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            db.beginTransaction();
            db.delete(TABLE_CART, COLUMN_USER_ID + " = ?", new String[]{userId});
            db.setTransactionSuccessful();
            return true;
        } finally {
            db.endTransaction();
        }
    }

    // Optional inner class
    public static class Library {
        public String name;
        public double lat, lng;

        public Library(String name, double lat, double lng) {
            this.name = name;
            this.lat = lat;
            this.lng = lng;
        }
    }
}
