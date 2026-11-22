package br.com.atlas.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "arquivos_geograficos")
data class ArquivoGeografico(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val nome: String,

    val caminhoLocal: String,

    val dataImportacao: Long,

    val quantidadePontos: Int
)