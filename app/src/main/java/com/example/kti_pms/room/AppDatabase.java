package com.example.kti_pms.room;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(
        entities = {
                TreeEntity.class,
                MarketEntity.class
        },
        version = 4, // ⬅️ Naikkan lagi 1x supaya schema reset bersih
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    public abstract TreeDao treeDao();
    public abstract MarketDao marketDao();

    private static volatile AppDatabase INSTANCE;

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "kti_room_db"
                            )
                            .fallbackToDestructiveMigration() // ⬅️ auto schema reset jika entity berubah
                            .allowMainThreadQueries() // Opsional: jika kamu ingin akses cepat (bisa dihapus)
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
