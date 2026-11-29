package br.com.atlas.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import br.com.atlas.app.data.model.Equipamento
import br.com.atlas.app.data.model.ResultadoPesquisa

@Dao
interface EquipamentoDao {

    @Insert
    suspend fun inserirTodos(equipamentos: List<Equipamento>)

    @Query("SELECT * FROM equipamentos WHERE arquivoOrigemId = :arquivoId")
    suspend fun listarPorArquivo(arquivoId: Int): List<Equipamento>

    @Query("""
    SELECT
        equipamentos.id AS id,
        equipamentos.identificador AS identificador,
        equipamentos.nome AS nome,
        equipamentos.descricao AS descricao,
        equipamentos.latitude AS latitude,
        equipamentos.longitude AS longitude,
        equipamentos.arquivoOrigemId AS arquivoOrigemId,
        arquivos_geograficos.nome AS nomeArquivo
    FROM equipamentos
    INNER JOIN arquivos_geograficos
        ON equipamentos.arquivoOrigemId = arquivos_geograficos.id
    WHERE :termo != '' AND ((:chaveExata IS NOT NULL
            AND equipamentos.identificador = :chaveExata)
        OR equipamentos.nome LIKE '%' || :termo || '%'
        OR equipamentos.descricao LIKE '%' || :termo || '%')
    ORDER BY equipamentos.nome
""")
    suspend fun pesquisarComOrigem(termo: String, chaveExata: String?): List<ResultadoPesquisa>


    @Query("""
        SELECT * FROM equipamentos
        WHERE :termo != '' AND (identificador = :termo
        OR nome LIKE '%' || :termo || '%'
        OR descricao LIKE '%' || :termo || '%')
    """)
    suspend fun pesquisar(termo: String): List<Equipamento>

    @Query("DELETE FROM equipamentos WHERE arquivoOrigemId = :arquivoId")
    suspend fun excluirPorArquivo(arquivoId: Int)

    @Query("SELECT COUNT(*) FROM equipamentos WHERE arquivoOrigemId = :arquivoId")
    suspend fun contarPorArquivo(arquivoId: Int): Int
}
