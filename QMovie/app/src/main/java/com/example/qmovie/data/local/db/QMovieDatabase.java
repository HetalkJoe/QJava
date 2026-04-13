package com.example.qmovie.data.local.db;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import com.example.qmovie.app.QMovieApp;
import com.example.qmovie.data.local.entity.FavoriteMovie;

@Database(entities = {FavoriteMovie.class}, version = 1, exportSchema = false)
public abstract class QMovieDatabase extends RoomDatabase {

    private static volatile QMovieDatabase instance;

    public abstract FavoriteMovieDao favoriteMovieDao();

    public static QMovieDatabase getInstance() {
        if (instance == null) {
            synchronized (QMovieDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                            QMovieApp.getInstance(),
                            QMovieDatabase.class,
                            "qmovie_db"
                    ).build();
                }
            }
        }
        return instance;
    }
}
