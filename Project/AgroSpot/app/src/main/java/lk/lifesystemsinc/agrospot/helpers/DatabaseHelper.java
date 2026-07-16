package lk.lifesystemsinc.agrospot.helpers;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "AgroSpotOffline.db";
    private static final int DATABASE_VERSION = 1;

    /// table and col
    public static final String TABLE_INVOICES = "offline_invoices";
    public static final String COLUMN_ID = "pk_id";
    public static final String COLUMN_INV_ID = "invoice_id";
    public static final String COLUMN_DATE = "issued_date";
    public static final String COLUMN_TOTAL = "total_price";
    public static final String COLUMN_PRODUCT_NAME = "product_name";
    public static final String COLUMN_BUYER_NAME = "buyer_name";
    public static final String COLUMN_SELLER_NAME = "seller_name";
    public static final String COLUMN_PRICE_PER_KILO = "price_per_kilo";
    public static final String COLUMN_QTY = "quantity";
    public static final String COLUMN_PAYMENT_STATUS = "payment_status";

    public DatabaseHelper(Context context) {

        super(context, DATABASE_NAME, null, DATABASE_VERSION);

    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String createTable = "CREATE TABLE " + TABLE_INVOICES + " (" +
                COLUMN_ID + " TEXT PRIMARY KEY, " +
                COLUMN_INV_ID + " TEXT, " +
                COLUMN_DATE + " TEXT, " +
                COLUMN_TOTAL + " REAL, " +
                COLUMN_PRODUCT_NAME + " TEXT, " +
                COLUMN_BUYER_NAME + " TEXT, " +
                COLUMN_SELLER_NAME + " TEXT, " +
                COLUMN_QTY + " REAL, " +
                COLUMN_PRICE_PER_KILO + " REAL,"+
                COLUMN_PAYMENT_STATUS+ " TEXT" +")";

        db.execSQL(createTable);

    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS " + TABLE_INVOICES);

        onCreate(db);

    }

}
