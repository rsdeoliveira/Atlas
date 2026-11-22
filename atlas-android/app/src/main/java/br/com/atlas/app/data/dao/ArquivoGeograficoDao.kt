package br.com.atlas.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import br.com.atlas.app.data.model.ArquivoGeografico
import androidx.room.Update

@Dao
interface ArquivoGeograficoDao {

    @Insert
    suspend fun inserir(arquivo: ArquivoGeografico): Long

    @Update
    suspend fun atualizar(arquivo: ArquivoGeografico)

    @Query("SELECT * FROM arquivos_geograficos WHERE nome = :nome LIMIT 1")
    suspend fun buscarPorNome(nome: String): ArquivoGeografico?

    @Query("SELECT * FROM arquivos_geograficos ORDER BY dataImportacao DESC")
    suspend fun listarTodos(): List<ArquivoGeografico>

    @Query("SELECT * FROM arquivos_geograficos WHERE id = :id")
    suspend fun buscarPorId(id: Int): ArquivoGeografico?

    @Query("DELETE FROM arquivos_geograficos WHERE id = :id")
    suspend fun excluirPorId(id: Int)
}