package br.com.atlas.app.data.dao

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import br.com.atlas.app.data.database.AtlasDatabase
import br.com.atlas.app.data.model.ArquivoGeografico
import br.com.atlas.app.data.model.Equipamento
import br.com.atlas.app.data.model.IdentificadorEquipamento
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EquipamentoDaoSearchTest {

    private lateinit var database: AtlasDatabase
    private lateinit var dao: EquipamentoDao

    @Before
    fun setUp() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AtlasDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = database.equipamentoDao()

        val arquivoId = database.arquivoGeograficoDao().inserir(
            ArquivoGeografico(
                nome = "equipamentos.kml",
                caminhoLocal = "",
                dataImportacao = 1L,
                quantidadePontos = 19
            )
        ).toInt()
        dao.inserirTodos(
            listOf(
                equipamento("1234", "Chave 1", "Dados fixture", arquivoId),
                equipamento("91234", "Similar 1", "Dados fixture", arquivoId),
                equipamento("12345", "Chave 2", "Dados fixture", arquivoId),
                equipamento("912345", "Similar 2", "Dados fixture", arquivoId),
                equipamento("123456", "Chave 3", "Dados fixture", arquivoId),
                equipamento("9123456", "Similar 3", "Dados fixture", arquivoId),
                equipamento("12345678912", "Chave 4", "Dados fixture", arquivoId),
                equipamento("123456789123", "CDC futuro", "Dados fixture", arquivoId),
                equipamento("BO123456789", "Chave 5", "Dados fixture", arquivoId),
                equipamento("XBO123456789", "Prefixo inválido", "Dados fixture", arquivoId),
                equipamento("D0123456789", "Chave 6", "Dados fixture", arquivoId),
                equipamento("AD0123456789", "Prefixo inválido 2", "Dados fixture", arquivoId),
                equipamento("001234", "Chave 7", "Dados fixture", arquivoId),
                equipamento("PB123456789", "Chave 8", "Dados fixture", arquivoId),
                equipamento("E0123456789", "Chave 9", "Dados fixture", arquivoId),
                equipamento("W0123456789", "Chave 10", "Dados fixture", arquivoId),
                equipamento("21L3", "Subestação futura", "Dados fixture", arquivoId),
                equipamento(null, "Bomba Norte", "Estação de tratamento", arquivoId),
                equipamento(null, "Outro equipamento", "Transformador leste", arquivoId)
            )
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun findsEachCurrentIdentifierFormatExactlyAndPreservesLeadingZeros() = runBlocking {
        val validKeys = listOf(
            "1234", "12345", "123456", "12345678912", "BO123456789", "D0123456789",
            "001234", "PB123456789", "E0123456789", "W0123456789"
        )

        validKeys.forEachIndexed { index, key ->
            assertEquals(listOf("Chave ${index + 1}"), pesquisar(key).map { it.nome })
        }
        assertEquals(emptyList<Any>(), pesquisar("123456789123").map { it.nome })
        assertEquals(emptyList<Any>(), pesquisar("21L3").map { it.nome })
    }

    @Test
    fun preservesTextSearchByNameAndDescription() = runBlocking {
        assertEquals(listOf("Bomba Norte"), pesquisar("Bomba").map { it.nome })
        assertEquals(listOf("Outro equipamento"), pesquisar("Transformador").map { it.nome })
    }

    @Test
    fun emptySearchReturnsNoResults() = runBlocking {
        assertEquals(emptyList<Any>(), pesquisar("").map { it.nome })
    }

    @Test
    fun partialIdentifierSearchReturnsNoResults() = runBlocking {
        assertEquals(emptyList<Any>(), pesquisar("234").map { it.nome })
        assertEquals(emptyList<Any>(), pesquisar("BO123").map { it.nome })
    }

    private suspend fun pesquisar(termo: String) = dao.pesquisarComOrigem(
        termo = termo,
        chaveExata = IdentificadorEquipamento.reconhecer(termo)
    )

    private fun equipamento(
        identificador: String?,
        nome: String,
        descricao: String,
        arquivoId: Int
    ) = Equipamento(
        identificador = identificador,
        nome = nome,
        descricao = descricao,
        latitude = -23.5,
        longitude = -46.6,
        arquivoOrigemId = arquivoId
    )
}
