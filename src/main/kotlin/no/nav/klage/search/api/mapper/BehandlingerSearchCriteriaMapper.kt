package no.nav.klage.search.api.mapper

import no.nav.klage.kodeverk.AzureGroup
import no.nav.klage.kodeverk.SattPaaVentReason
import no.nav.klage.kodeverk.Type
import no.nav.klage.kodeverk.hjemmel.Hjemmel
import no.nav.klage.kodeverk.ytelse.Ytelse
import no.nav.klage.search.api.view.AnketeamFerdigstilteOppgaverQueryParams
import no.nav.klage.search.api.view.AnketeamLedigeOppgaverQueryParams
import no.nav.klage.search.api.view.AnketeamOppgaverPaaVentQueryParams
import no.nav.klage.search.api.view.AnketeamUferdigeOppgaverQueryParams
import no.nav.klage.search.api.view.EnhetensFerdigstilteOppgaverQueryParams
import no.nav.klage.search.api.view.EnhetensOppgaverPaaVentQueryParams
import no.nav.klage.search.api.view.EnhetensUferdigeOppgaverQueryParams
import no.nav.klage.search.api.view.FerdigstilteOppgaverITRQueryParams
import no.nav.klage.search.api.view.KrolsReturnerteOppgaverQueryParams
import no.nav.klage.search.api.view.KrolsUferdigeOppgaverQueryParams
import no.nav.klage.search.api.view.LedigeOppgaverITRQueryParams
import no.nav.klage.search.api.view.MineFerdigstilteOppgaverQueryParams
import no.nav.klage.search.api.view.MineLedigeOppgaverCountQueryParams
import no.nav.klage.search.api.view.MineLedigeOppgaverQueryParams
import no.nav.klage.search.api.view.MineOppgaverPaaVentQueryParams
import no.nav.klage.search.api.view.MineReturnerteROLOppgaverQueryParams
import no.nav.klage.search.api.view.MineUferdigeOppgaverQueryParams
import no.nav.klage.search.api.view.OppgaverPaaVentITRQueryParams
import no.nav.klage.search.api.view.Rekkefoelge
import no.nav.klage.search.api.view.SearchPersonByFnrInput
import no.nav.klage.search.api.view.Sortering
import no.nav.klage.search.api.view.TildelteOppgaverITRQueryParams
import no.nav.klage.search.clients.klagelookup.KlageLookupClient
import no.nav.klage.search.domain.CountLedigeOppgaverMedUtgaattFristSearchCriteria
import no.nav.klage.search.domain.EnhetensFerdigstilteOppgaverSearchCriteria
import no.nav.klage.search.domain.EnhetensOppgaverPaaVentSearchCriteria
import no.nav.klage.search.domain.EnhetensUferdigeOppgaverSearchCriteria
import no.nav.klage.search.domain.FerdigstilteOppgaverForAssignedSaksbehandlerSearchCriteria
import no.nav.klage.search.domain.FerdigstilteOppgaverSearchCriteria
import no.nav.klage.search.domain.KrolsReturnerteOppgaverSearchCriteria
import no.nav.klage.search.domain.KrolsUferdigeOppgaverSearchCriteria
import no.nav.klage.search.domain.LedigeOppgaverSearchCriteria
import no.nav.klage.search.domain.OppgaverOmPersonSearchCriteria
import no.nav.klage.search.domain.OppgaverPaaVentForSaksbehandlerOrMedunderskriverSearchCriteria
import no.nav.klage.search.domain.OppgaverPaaVentSearchCriteria
import no.nav.klage.search.domain.Order
import no.nav.klage.search.domain.ReturnerteROLOppgaverForAssignedRolSearchCriteria
import no.nav.klage.search.domain.SortField
import no.nav.klage.search.domain.TildelteOppgaverSearchCriteria
import no.nav.klage.search.domain.UferdigeOppgaverForSaksbehandlerOrMedunderskriverOrRolSearchCriteria
import no.nav.klage.search.util.TokenUtil
import no.nav.klage.search.util.getLogger
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import java.time.LocalDate

@Service
class BehandlingerSearchCriteriaMapper(
    private val klageLookupClient: KlageLookupClient,
    private val tokenUtil: TokenUtil,
    @Value($$"#{T(java.time.LocalDate).parse('${LAST_DATE_FOR_OLD_DEFAULT_TYPES}')}")
    private val lastDateForOldDefaultTypes: LocalDate,
) {
    companion object {
        @Suppress("JAVA_CLASS_ON_COMPANION")
        private val logger = getLogger(javaClass.enclosingClass)

        private val DEFAULT_I_TR_TYPES =
            listOf(
                Type.ANKE_I_TRYGDERETTEN_FOER_2027,
                Type.BEGJAERING_OM_GJENOPPTAK_I_TRYGDERETTEN_FOER_2027,
                Type.ANKE_I_TRYGDERETTEN_ETTER_2027,
                Type.BEGJAERING_OM_GJENOPPTAK_I_TRYGDERETTEN_ETTER_2027,
            )

        private val ANKETEAM_LEDIGE_TYPER =
            listOf(
                Type.ANKE_FOER_2027,
                Type.ANKE_ETTER_2027,
                Type.BEGJAERING_OM_GJENOPPTAK_FOER_2027,
                Type.BEGJAERING_OM_GJENOPPTAK_ETTER_2027,
            )

        private val ANKETEAM_TILLATTE_TYPER =
            listOf(
                Type.ANKE_FOER_2027,
                Type.ANKE_I_TRYGDERETTEN_FOER_2027,
                Type.ANKE_ETTER_2027,
                Type.ANKE_I_TRYGDERETTEN_ETTER_2027,
                Type.BEGJAERING_OM_GJENOPPTAK_FOER_2027,
                Type.BEGJAERING_OM_GJENOPPTAK_I_TRYGDERETTEN_FOER_2027,
                Type.BEGJAERING_OM_GJENOPPTAK_ETTER_2027,
                Type.BEGJAERING_OM_GJENOPPTAK_I_TRYGDERETTEN_ETTER_2027,
                Type.BEHANDLING_ETTER_TRYGDERETTEN_OPPHEVET,
            )

        // Anke and gjenopptak types will eventually be zero for enhet outside of anketeam.
        private val ENHETENS_OPPGAVER_TILLATTE_TYPER_OLD =
            listOf(
                Type.KLAGE,
                Type.ANKE_FOER_2027,
                Type.ANKE_I_TRYGDERETTEN_FOER_2027,
                Type.BEHANDLING_ETTER_TRYGDERETTEN_OPPHEVET,
                Type.OMGJOERINGSKRAV,
                Type.BEGJAERING_OM_GJENOPPTAK_FOER_2027,
                Type.BEGJAERING_OM_GJENOPPTAK_I_TRYGDERETTEN_FOER_2027,
            )

        private val ENHETENS_OPPGAVER_TILLATTE_TYPER_NEW =
            listOf(
                Type.KLAGE,
                Type.OMGJOERINGSKRAV,
            )
    }

    // Ukjente eller ikke-tillatte typer ignoreres. Står ingen tillatte typer igjen, brukes alle tillatte,
    // slik at en tom liste aldri når Elasticsearch (tom liste betyr "ingen typefilter").
    private fun resolveAnketeamTyper(requestedTypeIds: List<String>): List<Type> =
        ANKETEAM_TILLATTE_TYPER
            .filter { it.id in requestedTypeIds }
            .ifEmpty { ANKETEAM_TILLATTE_TYPER }

    // Ukjente eller ikke-tillatte typer ignoreres. Står ingen tillatte typer igjen, brukes alle tillatte,
    // slik at en tom liste aldri når Elasticsearch (tom liste betyr "ingen typefilter").
    private fun resolveAnketeamTyperForLedigeOppgaver(requestedTypeIds: List<String>): List<Type> =
        ANKETEAM_LEDIGE_TYPER
            .filter { it.id in requestedTypeIds }
            .ifEmpty { ANKETEAM_LEDIGE_TYPER }

    private fun mapITRTypes(requestedTypeIds: List<String>): List<Type> =
        requestedTypeIds.map { Type.of(it) }.ifEmpty { DEFAULT_I_TR_TYPES }

    private fun resolveEnhetensOppgaverTyper(requestedTypeIds: List<String>): List<Type> =
        if (shouldUseNewDefaultTypes()) {
            ENHETENS_OPPGAVER_TILLATTE_TYPER_NEW
                .filter { it.id in requestedTypeIds }
                .ifEmpty { ENHETENS_OPPGAVER_TILLATTE_TYPER_NEW }
        } else {
            ENHETENS_OPPGAVER_TILLATTE_TYPER_OLD
                .filter { it.id in requestedTypeIds }
                .ifEmpty { ENHETENS_OPPGAVER_TILLATTE_TYPER_OLD }
        }

    private data class BehandlingPermissions(
        val kanBehandleEgenAnsatt: Boolean,
        val kanBehandleFortrolig: Boolean,
        val kanBehandleStrengtFortrolig: Boolean,
    )

    private fun resolvePermissions(navIdent: String = tokenUtil.getIdent()): BehandlingPermissions {
        val userGroups = klageLookupClient.getUserGroups(navIdent).groups
        return BehandlingPermissions(
            kanBehandleEgenAnsatt = userGroups.contains(AzureGroup.EGEN_ANSATT),
            kanBehandleFortrolig = userGroups.contains(AzureGroup.FORTROLIG),
            kanBehandleStrengtFortrolig = userGroups.contains(AzureGroup.STRENGT_FORTROLIG),
        )
    }

    fun toOppgaverOmPersonSearchCriteria(input: SearchPersonByFnrInput): OppgaverOmPersonSearchCriteria {
        val permissions = resolvePermissions()
        return OppgaverOmPersonSearchCriteria(
            fnr = input.query,
            offset = 0,
            limit = 500,
            kanBehandleEgenAnsatt = permissions.kanBehandleEgenAnsatt,
            kanBehandleFortrolig = permissions.kanBehandleFortrolig,
            kanBehandleStrengtFortrolig = permissions.kanBehandleStrengtFortrolig,
            sortField = SortField.MOTTATT,
            order = Order.DESC,
        )
    }

    // -- saksbehandlers oppgaver:

    fun toFerdigstilteOppgaverSearchCriteria(
        navIdent: String,
        queryParams: MineFerdigstilteOppgaverQueryParams,
    ): FerdigstilteOppgaverForAssignedSaksbehandlerSearchCriteria {
        val permissions = resolvePermissions()
        return FerdigstilteOppgaverForAssignedSaksbehandlerSearchCriteria(
            typer = queryParams.typer.map { Type.of(it) },
            ytelser = queryParams.ytelser.map { Ytelse.of(it) },
            hjemler = queryParams.hjemler.map { Hjemmel.of(it) },
            navIdent = navIdent,
            ferdigstiltFom = mapFrom(queryParams.ferdigstiltFrom),
            ferdigstiltTom = queryParams.ferdigstiltTo ?: LocalDate.now(),
            sortField = mapSortField(queryParams.sortering),
            order = mapOrder(rekkefoelge = queryParams.rekkefoelge, sortering = queryParams.sortering),
            offset = 0,
            limit = 9_999,
            kanBehandleEgenAnsatt = permissions.kanBehandleEgenAnsatt,
            kanBehandleFortrolig = permissions.kanBehandleFortrolig,
            kanBehandleStrengtFortrolig = permissions.kanBehandleStrengtFortrolig,
            fristFrom = mapFrom(queryParams.fristFrom),
            fristTo = mapFristTo(queryParams.fristTo),
            varsletFristFrom = mapFrom(queryParams.varsletFristFrom),
            varsletFristTo = mapFristTo(queryParams.varsletFristTo),
        )
    }

    fun toReturnerteROLOppgaverSearchCriteria(
        navIdent: String,
        queryParams: MineReturnerteROLOppgaverQueryParams,
    ): ReturnerteROLOppgaverForAssignedRolSearchCriteria {
        val permissions = resolvePermissions()
        return ReturnerteROLOppgaverForAssignedRolSearchCriteria(
            typer = queryParams.typer.map { Type.of(it) },
            ytelser = queryParams.ytelser.map { Ytelse.of(it) },
            hjemler = queryParams.hjemler.map { Hjemmel.of(it) },
            navIdent = navIdent,
            returnertFom = mapFrom(queryParams.returnertFrom),
            returnertTom = queryParams.returnertTo ?: LocalDate.now(),
            sortField = mapSortField(queryParams.sortering),
            order = mapOrder(rekkefoelge = queryParams.rekkefoelge, sortering = queryParams.sortering),
            offset = 0,
            limit = 9_999,
            kanBehandleEgenAnsatt = permissions.kanBehandleEgenAnsatt,
            kanBehandleFortrolig = permissions.kanBehandleFortrolig,
            kanBehandleStrengtFortrolig = permissions.kanBehandleStrengtFortrolig,
            fristFrom = mapFrom(queryParams.fristFrom),
            fristTo = mapFristTo(queryParams.fristTo),
            varsletFristFrom = mapFrom(queryParams.varsletFristFrom),
            varsletFristTo = mapFristTo(queryParams.varsletFristTo),
        )
    }

    fun toUferdigeOppgaverSearchCriteria(
        navIdent: String,
        queryParams: MineUferdigeOppgaverQueryParams,
    ): UferdigeOppgaverForSaksbehandlerOrMedunderskriverOrRolSearchCriteria {
        val permissions = resolvePermissions()
        return UferdigeOppgaverForSaksbehandlerOrMedunderskriverOrRolSearchCriteria(
            typer = queryParams.typer.map { Type.of(it) },
            ytelser = queryParams.ytelser.map { Ytelse.of(it) },
            hjemler = queryParams.hjemler.map { Hjemmel.of(it) },
            navIdent = navIdent,
            sortField = mapSortField(queryParams.sortering),
            order = mapOrder(rekkefoelge = queryParams.rekkefoelge, sortering = queryParams.sortering),
            offset = 0,
            limit = 9_999,
            kanBehandleEgenAnsatt = permissions.kanBehandleEgenAnsatt,
            kanBehandleFortrolig = permissions.kanBehandleFortrolig,
            kanBehandleStrengtFortrolig = permissions.kanBehandleStrengtFortrolig,
            fristFrom = mapFrom(queryParams.fristFrom),
            fristTo = mapFristTo(queryParams.fristTo),
            varsletFristFrom = mapFrom(queryParams.varsletFristFrom),
            varsletFristTo = mapFristTo(queryParams.varsletFristTo),
            helperStatusList = queryParams.helperStatusList,
        )
    }

    fun toOppgaverPaaVentSearchCriteria(
        navIdent: String,
        queryParams: MineOppgaverPaaVentQueryParams,
    ): OppgaverPaaVentForSaksbehandlerOrMedunderskriverSearchCriteria {
        val permissions = resolvePermissions()
        return OppgaverPaaVentForSaksbehandlerOrMedunderskriverSearchCriteria(
            typer = queryParams.typer.map { Type.of(it) },
            ytelser = queryParams.ytelser.map { Ytelse.of(it) },
            hjemler = queryParams.hjemler.map { Hjemmel.of(it) },
            navIdent = navIdent,
            sattPaaVentReasons = queryParams.sattPaaVentReasonIds.map { SattPaaVentReason.of(it) },
            sortField = mapSortField(queryParams.sortering),
            order = mapOrder(rekkefoelge = queryParams.rekkefoelge, sortering = queryParams.sortering),
            offset = 0,
            limit = 9_999,
            kanBehandleEgenAnsatt = permissions.kanBehandleEgenAnsatt,
            kanBehandleFortrolig = permissions.kanBehandleFortrolig,
            kanBehandleStrengtFortrolig = permissions.kanBehandleStrengtFortrolig,
            fristFrom = mapFrom(queryParams.fristFrom),
            fristTo = mapFristTo(queryParams.fristTo),
            varsletFristFrom = mapFrom(queryParams.varsletFristFrom),
            varsletFristTo = mapFristTo(queryParams.varsletFristTo),
        )
    }

    // -- enhetens oppgaver:

    fun toEnhetensFerdigstilteOppgaverSearchCriteria(
        enhetId: String,
        queryParams: EnhetensFerdigstilteOppgaverQueryParams,
    ): EnhetensFerdigstilteOppgaverSearchCriteria {
        val permissions = resolvePermissions()
        return EnhetensFerdigstilteOppgaverSearchCriteria(
            typer = resolveEnhetensOppgaverTyper(queryParams.typer),
            ytelser = queryParams.ytelser.map { Ytelse.of(it) },
            hjemler = queryParams.hjemler.map { Hjemmel.of(it) },
            enhetId = enhetId,
            saksbehandlere = queryParams.tildelteSaksbehandlere,
            ferdigstiltFom = mapFrom(queryParams.ferdigstiltFrom),
            ferdigstiltTom = queryParams.ferdigstiltTo ?: LocalDate.now(),
            sortField = mapSortField(queryParams.sortering),
            order = mapOrder(rekkefoelge = queryParams.rekkefoelge, sortering = queryParams.sortering),
            offset = 0,
            limit = 9_999,
            kanBehandleEgenAnsatt = permissions.kanBehandleEgenAnsatt,
            kanBehandleFortrolig = permissions.kanBehandleFortrolig,
            kanBehandleStrengtFortrolig = permissions.kanBehandleStrengtFortrolig,
            fristFrom = mapFrom(queryParams.fristFrom),
            fristTo = mapFristTo(queryParams.fristTo),
            varsletFristFrom = mapFrom(queryParams.varsletFristFrom),
            varsletFristTo = mapFristTo(queryParams.varsletFristTo),
        )
    }

    fun toEnhetensOppgaverPaaVentSearchCriteria(
        enhetId: String,
        queryParams: EnhetensOppgaverPaaVentQueryParams,
    ): EnhetensOppgaverPaaVentSearchCriteria {
        val permissions = resolvePermissions()
        return EnhetensOppgaverPaaVentSearchCriteria(
            typer = resolveEnhetensOppgaverTyper(queryParams.typer),
            ytelser = queryParams.ytelser.map { Ytelse.of(it) },
            hjemler = queryParams.hjemler.map { Hjemmel.of(it) },
            enhetId = enhetId,
            saksbehandlere = queryParams.tildelteSaksbehandlere,
            medunderskrivere = queryParams.medunderskrivere,
            sattPaaVentReasons = queryParams.sattPaaVentReasonIds.map { SattPaaVentReason.of(it) },
            sortField = mapSortField(queryParams.sortering),
            order = mapOrder(rekkefoelge = queryParams.rekkefoelge, sortering = queryParams.sortering),
            offset = 0,
            limit = 9_999,
            kanBehandleEgenAnsatt = permissions.kanBehandleEgenAnsatt,
            kanBehandleFortrolig = permissions.kanBehandleFortrolig,
            kanBehandleStrengtFortrolig = permissions.kanBehandleStrengtFortrolig,
            fristFrom = mapFrom(queryParams.fristFrom),
            fristTo = mapFristTo(queryParams.fristTo),
            varsletFristFrom = mapFrom(queryParams.varsletFristFrom),
            varsletFristTo = mapFristTo(queryParams.varsletFristTo),
        )
    }

    fun toEnhetensUferdigeOppgaverSearchCriteria(
        enhetId: String,
        queryParams: EnhetensUferdigeOppgaverQueryParams,
    ): EnhetensUferdigeOppgaverSearchCriteria {
        val permissions = resolvePermissions()
        return EnhetensUferdigeOppgaverSearchCriteria(
            typer = resolveEnhetensOppgaverTyper(queryParams.typer),
            ytelser = queryParams.ytelser.map { Ytelse.of(it) },
            hjemler = queryParams.hjemler.map { Hjemmel.of(it) },
            enhetId = enhetId,
            saksbehandlere = queryParams.tildelteSaksbehandlere,
            medunderskrivere = queryParams.medunderskrivere,
            sortField = mapSortField(queryParams.sortering),
            order = mapOrder(rekkefoelge = queryParams.rekkefoelge, sortering = queryParams.sortering),
            offset = 0,
            limit = 9_999,
            kanBehandleEgenAnsatt = permissions.kanBehandleEgenAnsatt,
            kanBehandleFortrolig = permissions.kanBehandleFortrolig,
            kanBehandleStrengtFortrolig = permissions.kanBehandleStrengtFortrolig,
            fristFrom = mapFrom(queryParams.fristFrom),
            fristTo = mapFristTo(queryParams.fristTo),
            varsletFristFrom = mapFrom(queryParams.varsletFristFrom),
            varsletFristTo = mapFristTo(queryParams.varsletFristTo),
            helperStatusList = queryParams.helperStatusList,
        )
    }

    // -- anketeamets oppgaver:

    fun toAnketeamFerdigstilteOppgaverSearchCriteria(
        queryParams: AnketeamFerdigstilteOppgaverQueryParams,
    ): FerdigstilteOppgaverSearchCriteria {
        val permissions = resolvePermissions()
        return FerdigstilteOppgaverSearchCriteria(
            typer = resolveAnketeamTyper(queryParams.typer),
            ytelser = queryParams.ytelser.map { Ytelse.of(it) },
            hjemler = queryParams.hjemler.map { Hjemmel.of(it) },
            saksbehandlere = queryParams.tildelteSaksbehandlere,
            medunderskrivere = queryParams.medunderskrivere,
            ferdigstiltFom = mapFrom(queryParams.ferdigstiltFrom),
            ferdigstiltTom = queryParams.ferdigstiltTo ?: LocalDate.now(),
            sortField = mapSortField(queryParams.sortering),
            order = mapOrder(rekkefoelge = queryParams.rekkefoelge, sortering = queryParams.sortering),
            offset = 0,
            limit = 9_999,
            kanBehandleEgenAnsatt = permissions.kanBehandleEgenAnsatt,
            kanBehandleFortrolig = permissions.kanBehandleFortrolig,
            kanBehandleStrengtFortrolig = permissions.kanBehandleStrengtFortrolig,
            fristFrom = mapFrom(queryParams.fristFrom),
            fristTo = mapFristTo(queryParams.fristTo),
            varsletFristFrom = mapFrom(queryParams.varsletFristFrom),
            varsletFristTo = mapFristTo(queryParams.varsletFristTo),
        )
    }

    fun toAnketeamOppgaverPaaVentSearchCriteria(queryParams: AnketeamOppgaverPaaVentQueryParams): OppgaverPaaVentSearchCriteria {
        val permissions = resolvePermissions()
        return OppgaverPaaVentSearchCriteria(
            typer = resolveAnketeamTyper(queryParams.typer),
            ytelser = queryParams.ytelser.map { Ytelse.of(it) },
            hjemler = queryParams.hjemler.map { Hjemmel.of(it) },
            saksbehandlere = queryParams.tildelteSaksbehandlere,
            medunderskrivere = queryParams.medunderskrivere,
            sattPaaVentReasons = queryParams.sattPaaVentReasonIds.map { SattPaaVentReason.of(it) },
            sortField = mapSortField(queryParams.sortering),
            order = mapOrder(rekkefoelge = queryParams.rekkefoelge, sortering = queryParams.sortering),
            offset = 0,
            limit = 9_999,
            kanBehandleEgenAnsatt = permissions.kanBehandleEgenAnsatt,
            kanBehandleFortrolig = permissions.kanBehandleFortrolig,
            kanBehandleStrengtFortrolig = permissions.kanBehandleStrengtFortrolig,
            fristFrom = mapFrom(queryParams.fristFrom),
            fristTo = mapFristTo(queryParams.fristTo),
            varsletFristFrom = mapFrom(queryParams.varsletFristFrom),
            varsletFristTo = mapFristTo(queryParams.varsletFristTo),
        )
    }

    fun toAnketeamUferdigeOppgaverSearchCriteria(queryParams: AnketeamUferdigeOppgaverQueryParams): TildelteOppgaverSearchCriteria {
        val permissions = resolvePermissions()
        return TildelteOppgaverSearchCriteria(
            typer = resolveAnketeamTyper(queryParams.typer),
            ytelser = queryParams.ytelser.map { Ytelse.of(it) },
            hjemler = queryParams.hjemler.map { Hjemmel.of(it) },
            saksbehandlere = queryParams.tildelteSaksbehandlere,
            medunderskrivere = queryParams.medunderskrivere,
            sortField = mapSortField(queryParams.sortering),
            order = mapOrder(rekkefoelge = queryParams.rekkefoelge, sortering = queryParams.sortering),
            offset = 0,
            limit = 9_999,
            kanBehandleEgenAnsatt = permissions.kanBehandleEgenAnsatt,
            kanBehandleFortrolig = permissions.kanBehandleFortrolig,
            kanBehandleStrengtFortrolig = permissions.kanBehandleStrengtFortrolig,
            fristFrom = mapFrom(queryParams.fristFrom),
            fristTo = mapFristTo(queryParams.fristTo),
            varsletFristFrom = mapFrom(queryParams.varsletFristFrom),
            varsletFristTo = mapFristTo(queryParams.varsletFristTo),
            helperStatusList = queryParams.helperStatusList,
        )
    }

    fun toAnketeamLedigeOppgaverSearchCriteria(queryParams: AnketeamLedigeOppgaverQueryParams): LedigeOppgaverSearchCriteria {
        val permissions = resolvePermissions()
        return LedigeOppgaverSearchCriteria(
            typer = resolveAnketeamTyperForLedigeOppgaver(queryParams.typer),
            ytelser = queryParams.ytelser.map { Ytelse.of(it) },
            hjemler = queryParams.hjemler.map { Hjemmel.of(it) },
            sortField = mapSortField(queryParams.sortering),
            order = mapOrder(rekkefoelge = queryParams.rekkefoelge, sortering = queryParams.sortering),
            offset = 0,
            limit = 9_999,
            kanBehandleEgenAnsatt = permissions.kanBehandleEgenAnsatt,
            kanBehandleFortrolig = permissions.kanBehandleFortrolig,
            kanBehandleStrengtFortrolig = permissions.kanBehandleStrengtFortrolig,
            fristFrom = mapFrom(queryParams.fristFrom),
            fristTo = mapFristTo(queryParams.fristTo),
            varsletFristFrom = mapFrom(queryParams.varsletFristFrom),
            varsletFristTo = mapFristTo(queryParams.varsletFristTo),
        )
    }

    fun toKrolsUferdigeOppgaverSearchCriteria(queryParams: KrolsUferdigeOppgaverQueryParams): KrolsUferdigeOppgaverSearchCriteria {
        val permissions = resolvePermissions()
        return KrolsUferdigeOppgaverSearchCriteria(
            typer = queryParams.typer.map { Type.of(it) },
            ytelser = queryParams.ytelser.map { Ytelse.of(it) },
            hjemler = queryParams.hjemler.map { Hjemmel.of(it) },
            rolList = queryParams.tildelteRol,
            sortField = mapSortField(queryParams.sortering),
            order = mapOrder(rekkefoelge = queryParams.rekkefoelge, sortering = queryParams.sortering),
            offset = 0,
            limit = 9_999,
            kanBehandleEgenAnsatt = permissions.kanBehandleEgenAnsatt,
            kanBehandleFortrolig = permissions.kanBehandleFortrolig,
            kanBehandleStrengtFortrolig = permissions.kanBehandleStrengtFortrolig,
            fristFrom = mapFrom(queryParams.fristFrom),
            fristTo = mapFristTo(queryParams.fristTo),
            varsletFristFrom = mapFrom(queryParams.varsletFristFrom),
            varsletFristTo = mapFristTo(queryParams.varsletFristTo),
        )
    }

    fun toKrolsReturnerteOppgaverSearchCriteria(queryParams: KrolsReturnerteOppgaverQueryParams): KrolsReturnerteOppgaverSearchCriteria {
        val permissions = resolvePermissions()
        return KrolsReturnerteOppgaverSearchCriteria(
            typer = queryParams.typer.map { Type.of(it) },
            ytelser = queryParams.ytelser.map { Ytelse.of(it) },
            hjemler = queryParams.hjemler.map { Hjemmel.of(it) },
            returnertFom = mapFrom(queryParams.returnertFrom),
            returnertTom = queryParams.returnertTo ?: LocalDate.now(),
            sortField = mapSortField(queryParams.sortering),
            order = mapOrder(rekkefoelge = queryParams.rekkefoelge, sortering = queryParams.sortering),
            offset = 0,
            limit = 9_999,
            kanBehandleEgenAnsatt = permissions.kanBehandleEgenAnsatt,
            kanBehandleFortrolig = permissions.kanBehandleFortrolig,
            kanBehandleStrengtFortrolig = permissions.kanBehandleStrengtFortrolig,
            fristFrom = mapFrom(queryParams.fristFrom),
            fristTo = mapFristTo(queryParams.fristTo),
            varsletFristFrom = mapFrom(queryParams.varsletFristFrom),
            varsletFristTo = mapFristTo(queryParams.varsletFristTo),
        )
    }

    // -- ledige oppgaver:

    fun toLedigeOppgaverSearchCriteria(queryParams: MineLedigeOppgaverQueryParams): LedigeOppgaverSearchCriteria {
        val permissions = resolvePermissions()
        return LedigeOppgaverSearchCriteria(
            typer = queryParams.typer.map { Type.of(it) },
            ytelser = queryParams.ytelser.map { Ytelse.of(it) },
            hjemler = queryParams.hjemler.map { Hjemmel.of(it) },
            sortField = mapSortField(queryParams.sortering),
            order = mapOrder(rekkefoelge = queryParams.rekkefoelge, sortering = queryParams.sortering),
            offset = 0,
            limit = 9_999,
            kanBehandleEgenAnsatt = permissions.kanBehandleEgenAnsatt,
            kanBehandleFortrolig = permissions.kanBehandleFortrolig,
            kanBehandleStrengtFortrolig = permissions.kanBehandleStrengtFortrolig,
            fristFrom = mapFrom(queryParams.fristFrom),
            fristTo = mapFristTo(queryParams.fristTo),
            varsletFristFrom = mapFrom(queryParams.varsletFristFrom),
            varsletFristTo = mapFristTo(queryParams.varsletFristTo),
        )
    }

    fun toSearchCriteriaForLedigeMedUtgaattFrist(
        queryParams: MineLedigeOppgaverCountQueryParams,
    ): CountLedigeOppgaverMedUtgaattFristSearchCriteria {
        val permissions = resolvePermissions()
        return CountLedigeOppgaverMedUtgaattFristSearchCriteria(
            typer = queryParams.typer.map { Type.of(it) },
            ytelser = queryParams.ytelser.map { Ytelse.of(it) },
            hjemler = queryParams.hjemler.map { Hjemmel.of(it) },
            fristFrom = LocalDate.now().minusYears(15),
            fristTo = LocalDate.now().minusDays(1),
            varsletFristFrom = LocalDate.now().minusYears(15),
            varsletFristTo = LocalDate.now().plusYears(15),
            kanBehandleEgenAnsatt = permissions.kanBehandleEgenAnsatt,
            kanBehandleFortrolig = permissions.kanBehandleFortrolig,
            kanBehandleStrengtFortrolig = permissions.kanBehandleStrengtFortrolig,
        )
    }

    // -- oppgaver:

    fun toTildelteOppgaverSearchCriteria(queryParams: TildelteOppgaverITRQueryParams): TildelteOppgaverSearchCriteria {
        val permissions = resolvePermissions()
        return TildelteOppgaverSearchCriteria(
            typer = mapITRTypes(queryParams.typer),
            ytelser = queryParams.ytelser.map { Ytelse.of(it) },
            hjemler = queryParams.hjemler.map { Hjemmel.of(it) },
            saksbehandlere = queryParams.tildelteSaksbehandlere,
            medunderskrivere = queryParams.medunderskrivere,
            sortField = mapSortField(queryParams.sortering),
            order = mapOrder(rekkefoelge = queryParams.rekkefoelge, sortering = queryParams.sortering),
            offset = 0,
            limit = 9_999,
            kanBehandleEgenAnsatt = permissions.kanBehandleEgenAnsatt,
            kanBehandleFortrolig = permissions.kanBehandleFortrolig,
            kanBehandleStrengtFortrolig = permissions.kanBehandleStrengtFortrolig,
            fristFrom = mapFrom(queryParams.fristFrom),
            fristTo = mapFristTo(queryParams.fristTo),
            varsletFristFrom = mapFrom(queryParams.varsletFristFrom),
            varsletFristTo = mapFristTo(queryParams.varsletFristTo),
            helperStatusList = queryParams.helperStatusList,
        )
    }

    fun toOppgaverPaaVentSearchCriteria(queryParams: OppgaverPaaVentITRQueryParams): OppgaverPaaVentSearchCriteria {
        val permissions = resolvePermissions()
        return OppgaverPaaVentSearchCriteria(
            typer = mapITRTypes(queryParams.typer),
            ytelser = queryParams.ytelser.map { Ytelse.of(it) },
            hjemler = queryParams.hjemler.map { Hjemmel.of(it) },
            saksbehandlere = queryParams.tildelteSaksbehandlere,
            medunderskrivere = queryParams.medunderskrivere,
            sattPaaVentReasons = queryParams.sattPaaVentReasonIds.map { SattPaaVentReason.of(it) },
            sortField = mapSortField(queryParams.sortering),
            order = mapOrder(rekkefoelge = queryParams.rekkefoelge, sortering = queryParams.sortering),
            offset = 0,
            limit = 9_999,
            kanBehandleEgenAnsatt = permissions.kanBehandleEgenAnsatt,
            kanBehandleFortrolig = permissions.kanBehandleFortrolig,
            kanBehandleStrengtFortrolig = permissions.kanBehandleStrengtFortrolig,
            fristFrom = mapFrom(queryParams.fristFrom),
            fristTo = mapFristTo(queryParams.fristTo),
            varsletFristFrom = mapFrom(queryParams.varsletFristFrom),
            varsletFristTo = mapFristTo(queryParams.varsletFristTo),
        )
    }

    fun toFerdigstilteOppgaverSearchCriteria(queryParams: FerdigstilteOppgaverITRQueryParams): FerdigstilteOppgaverSearchCriteria {
        val permissions = resolvePermissions()
        return FerdigstilteOppgaverSearchCriteria(
            typer = mapITRTypes(queryParams.typer),
            ytelser = queryParams.ytelser.map { Ytelse.of(it) },
            hjemler = queryParams.hjemler.map { Hjemmel.of(it) },
            saksbehandlere = queryParams.tildelteSaksbehandlere,
            medunderskrivere = queryParams.medunderskrivere,
            ferdigstiltFom = mapFrom(queryParams.ferdigstiltFrom),
            ferdigstiltTom = queryParams.ferdigstiltTo ?: LocalDate.now(),
            sortField = mapSortField(queryParams.sortering),
            order = mapOrder(rekkefoelge = queryParams.rekkefoelge, sortering = queryParams.sortering),
            offset = 0,
            limit = 9_999,
            kanBehandleEgenAnsatt = permissions.kanBehandleEgenAnsatt,
            kanBehandleFortrolig = permissions.kanBehandleFortrolig,
            kanBehandleStrengtFortrolig = permissions.kanBehandleStrengtFortrolig,
            fristFrom = mapFrom(queryParams.fristFrom),
            fristTo = mapFristTo(queryParams.fristTo),
            varsletFristFrom = mapFrom(queryParams.varsletFristFrom),
            varsletFristTo = mapFristTo(queryParams.varsletFristTo),
        )
    }

    fun toLedigeOppgaverSearchCriteria(queryParams: LedigeOppgaverITRQueryParams): LedigeOppgaverSearchCriteria {
        val permissions = resolvePermissions()
        return LedigeOppgaverSearchCriteria(
            typer = mapITRTypes(queryParams.typer),
            ytelser = queryParams.ytelser.map { Ytelse.of(it) },
            hjemler = queryParams.hjemler.map { Hjemmel.of(it) },
            sortField = mapSortField(queryParams.sortering),
            order = mapOrder(rekkefoelge = queryParams.rekkefoelge, sortering = queryParams.sortering),
            offset = 0,
            limit = 9_999,
            kanBehandleEgenAnsatt = permissions.kanBehandleEgenAnsatt,
            kanBehandleFortrolig = permissions.kanBehandleFortrolig,
            kanBehandleStrengtFortrolig = permissions.kanBehandleStrengtFortrolig,
            fristFrom = mapFrom(queryParams.fristFrom),
            fristTo = mapFristTo(queryParams.fristTo),
            varsletFristFrom = mapFrom(queryParams.varsletFristFrom),
            varsletFristTo = mapFristTo(queryParams.varsletFristTo),
        )
    }

    private fun mapSortField(sortering: Sortering?): SortField =
        when (sortering) {
            Sortering.MOTTATT -> SortField.MOTTATT
            Sortering.FRIST -> SortField.FRIST
            Sortering.ALDER -> SortField.ALDER
            Sortering.PAA_VENT_FROM -> SortField.PAA_VENT_FROM
            Sortering.PAA_VENT_TO -> SortField.PAA_VENT_TO
            Sortering.AVSLUTTET_AV_SAKSBEHANDLER -> SortField.AVSLUTTET_AV_SAKSBEHANDLER
            Sortering.RETURNERT_FRA_ROL -> SortField.RETURNERT_FRA_ROL
            Sortering.VARSLET_FRIST -> SortField.VARSLET_FRIST
            Sortering.SENDT_TIL_TRYGDERETTEN -> SortField.SENDT_TIL_TRYGDERETTEN
            else -> SortField.FRIST
        }

    private fun mapOrder(
        rekkefoelge: Rekkefoelge?,
        sortering: Sortering?,
    ): Order =
        if (rekkefoelge == Rekkefoelge.SYNKENDE) {
            if (sortering == Sortering.ALDER) {
                Order.ASC
            } else {
                Order.DESC
            }
        } else {
            if (sortering == Sortering.ALDER) {
                Order.DESC
            } else {
                Order.ASC
            }
        }

    private fun mapFrom(from: LocalDate?): LocalDate = from ?: LocalDate.now().minusDays(36500)

    private fun mapFristTo(fristTo: LocalDate?): LocalDate = fristTo ?: LocalDate.now().plusDays(36500)

    fun shouldUseNewDefaultTypes(): Boolean = LocalDate.now().isAfter(lastDateForOldDefaultTypes)
}
