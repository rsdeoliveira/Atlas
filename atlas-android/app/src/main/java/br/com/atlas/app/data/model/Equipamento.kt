package br.com.atlas.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "equipamentos")
data class Equipamento(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val identificador: String?,

    val nome: String?,

    val descricao: String?,

    val latitude: Double,

    val longitude: Double,

    val arquivoOrigemId: Int
)