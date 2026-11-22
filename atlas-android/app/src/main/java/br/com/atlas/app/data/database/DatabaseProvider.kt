package br.com.atlas.app.data.database

import android.content.Context
import androidx.room.Room

object DatabaseProvider {

    @Volatile
    private var INSTANCE: AtlasDatabase? = null

    fun getDatabase(context: Context): AtlasDatabase {

        return INSTANCE ?: synchronized(this) {

            val instance = Room.databaseBuilder(
                context.applicationContext,
                AtlasDatabase::class.java,
                "atlas_database"
            ).build()

            INSTANCE = instance

            instance
        }
    }
}