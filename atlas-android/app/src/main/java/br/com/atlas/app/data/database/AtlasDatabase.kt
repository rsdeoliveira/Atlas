package br.com.atlas.app.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import br.com.atlas.app.data.dao.ArquivoGeograficoDao
import br.com.atlas.app.data.dao.EquipamentoDao
import br.com.atlas.app.data.model.ArquivoGeografico
import br.com.atlas.app.data.model.Equipamento

@Database(
    entities = [
        ArquivoGeografico::class,
        Equipamento::class
    ],
    version = 1,
    exportSchema = true
)
abstract class AtlasDatabase : RoomDatabase() {

    abstract fun arquivoGeograficoDao(): ArquivoGeograficoDao

    abstract fun equipamentoDao(): EquipamentoDao
}