package no.nav.klage.search.api.mapper

import io.mockk.every
import io.mockk.mockk
import no.nav.klage.kodeverk.Type
import no.nav.klage.search.api.view.FerdigstilteOppgaverITRQueryParams
import no.nav.klage.search.api.view.LedigeOppgaverITRQueryParams
import no.nav.klage.search.api.view.OppgaverPaaVentITRQueryParams
import no.nav.klage.search.api.view.TildelteOppgaverITRQueryParams
import no.nav.klage.search.clients.klagelookup.KlageLookupClient
import no.nav.klage.search.clients.klagelookup.SaksbehandlerGroups
import no.nav.klage.search.util.TokenUtil
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.time.LocalDate

class BehandlingerSearchCriteriaMapperTest {
    private val klageLookupClient = mockk<KlageLookupClient>()
    private val tokenUtil = mockk<TokenUtil>()
    private val mapper =
        BehandlingerSearchCriteriaMapper(
            klageLookupClient = klageLookupClient,
            tokenUtil = tokenUtil,
            lastDateForOldDefaultTypes = LocalDate.of(2026, 12, 31),
        )

    init {
        every { tokenUtil.getIdent() } returns "test-ident"
        every { klageLookupClient.getUserGroups(any()) } returns SaksbehandlerGroups(emptyList())
    }

    @Test
    fun `uses the I TR default types when no types are requested`() {
        val expectedTypes =
            listOf(
                Type.ANKE_I_TRYGDERETTEN_FOER_2027,
                Type.BEGJAERING_OM_GJENOPPTAK_I_TRYGDERETTEN_FOER_2027,
                Type.ANKE_I_TRYGDERETTEN_ETTER_2027,
                Type.BEGJAERING_OM_GJENOPPTAK_I_TRYGDERETTEN_ETTER_2027,
            )

        val tildelteCriteria =
            mapper.toTildelteOppgaverSearchCriteria(
                TildelteOppgaverITRQueryParams(
                    typer = emptyList(),
                    fristFrom = null,
                    fristTo = null,
                    varsletFristFrom = null,
                    varsletFristTo = null,
                ),
            )
        val paaVentCriteria =
            mapper.toOppgaverPaaVentSearchCriteria(
                OppgaverPaaVentITRQueryParams(
                    typer = emptyList(),
                    fristFrom = null,
                    fristTo = null,
                    varsletFristFrom = null,
                    varsletFristTo = null,
                ),
            )
        val ledigeCriteria =
            mapper.toLedigeOppgaverSearchCriteria(
                LedigeOppgaverITRQueryParams(
                    typer = emptyList(),
                    fristFrom = null,
                    fristTo = null,
                    varsletFristFrom = null,
                    varsletFristTo = null,
                ),
            )
        val ferdigstilteCriteria =
            mapper.toFerdigstilteOppgaverSearchCriteria(
                FerdigstilteOppgaverITRQueryParams(
                    typer = emptyList(),
                    ferdigstiltFrom = null,
                    ferdigstiltTo = null,
                    fristFrom = null,
                    fristTo = null,
                    varsletFristFrom = null,
                    varsletFristTo = null,
                ),
            )

        assertThat(tildelteCriteria.typer).containsExactlyElementsOf(expectedTypes)
        assertThat(paaVentCriteria.typer).containsExactlyElementsOf(expectedTypes)
        assertThat(ledigeCriteria.typer).containsExactlyElementsOf(expectedTypes)
        assertThat(ferdigstilteCriteria.typer).containsExactlyElementsOf(expectedTypes)
    }

    @Test
    fun `preserves explicitly requested type outside the ITR defaults`() {
        val criteria =
            mapper.toTildelteOppgaverSearchCriteria(
                TildelteOppgaverITRQueryParams(
                    typer = listOf(Type.KLAGE.id),
                    fristFrom = null,
                    fristTo = null,
                    varsletFristFrom = null,
                    varsletFristTo = null,
                ),
            )

        assertThat(criteria.typer).containsExactly(Type.KLAGE)
    }
}
