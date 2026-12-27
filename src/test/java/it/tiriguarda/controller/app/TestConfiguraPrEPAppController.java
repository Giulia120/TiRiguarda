package it.tiriguarda.controller.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import it.tiriguarda.dao.DAOFactory;
import it.tiriguarda.dao.ProtocolloPrEPDAO;
import it.tiriguarda.dao.mem.Storage;
import it.tiriguarda.domain.ProtocolloPrEP;
import it.tiriguarda.domain.ProtocolloPrEPOnDemand;
import it.tiriguarda.domain.SessoBiologico;
import it.tiriguarda.domain.TipologiaPrEP;
import it.tiriguarda.domain.Utente;
import it.tiriguarda.dto.ProtocolloPrEPBean;
import it.tiriguarda.exception.ProtocolloAttivoException;
import it.tiriguarda.service.SessionManager;


/**
 * Test class for PrEPAppController.
 * author: Caterina Spinelli
 */

	class TestConfiguraPrEPAppController {
		private PrEPAppController controller;
		private Utente utenteTest;
		
		@BeforeEach
		void setUp() {
			controller = new PrEPAppController();
		}
		
		@AfterEach
		void tearDown() {
			SessionManager.getInstance().clearSessione();
			Storage.getInstance().getProtocolli().clear();
			Storage.getInstance().getSms().clear();
		}
		
		private void fakeUtente(String username, SessoBiologico sesso) {
			utenteTest = new Utente(username , "password", sesso, "342776990");
			SessionManager.getInstance().setUtenteLoggato(utenteTest);
		}
		
		@Test
		@DisplayName("Configura una PrEP On Demand femminile con data di fine corretta (+7)")
		void testConfiguraPrEPOndemandFemminile() {
			fakeUtente("Utente1", SessoBiologico.FEMMINILE);
			ProtocolloPrEPBean bean = new ProtocolloPrEPBean();
			LocalDate dataInizio = LocalDate.now();
			bean.setTipoPrEP(TipologiaPrEP.ON_DEMAND);
			bean.setDataInizio(dataInizio);
			bean.setStatoPrEP(true);
			
			controller.configuraPrEP(bean);
			ProtocolloPrEPDAO dao = DAOFactory.getDAOFactory().createProtocolloPrEPDAO();
			ProtocolloPrEP protocollo = dao.trovaProtocolloAttivo(utenteTest.getUsername());
			
			assertEquals(dataInizio.plusDays(7), protocollo.getDataFine());
		}
		
		
		@Test
		@DisplayName("Lancia eccezione se si tenta di configurare una PrEP che si sovrappone ad un'altra")
		void testConfiguraPrEPConSovrapposizioneLanciaEccezione() {
			fakeUtente("Utente2", SessoBiologico.MASCHILE);
			ProtocolloPrEPDAO dao = DAOFactory.getDAOFactory().createProtocolloPrEPDAO();
			LocalDate inizioEsistente = LocalDate.now().minusDays(5);
			LocalDate fineEsistente = inizioEsistente.plusDays(2);
			ProtocolloPrEP esistente = new ProtocolloPrEPOnDemand("id-test-1", utenteTest.getUsername(), inizioEsistente, false, fineEsistente);
			dao.configuraProtocollo(esistente);
			
			ProtocolloPrEPBean bean = new ProtocolloPrEPBean();
			bean.setDataInizio(fineEsistente);
			bean.setTipoPrEP(TipologiaPrEP.DAILY);
			bean.setStatoPrEP(true);
			
			
			assertThrows(ProtocolloAttivoException.class, () -> controller.configuraPrEP(bean));
		}
		
		@Test
		@DisplayName("Disattiva una PrEP On Demand scaduta quando si chiama concludiProtocolliScaduti")
		void testConcludiProtocolloOnDemandScaduto() {
			fakeUtente("Utente3", SessoBiologico.MASCHILE);
			ProtocolloPrEPDAO dao = DAOFactory.getDAOFactory().createProtocolloPrEPDAO();
			LocalDate inizio = LocalDate.now().minusDays(10);
			ProtocolloPrEP protocollo = new ProtocolloPrEPOnDemand("id-test-1", utenteTest.getUsername(), inizio, true, inizio.plusDays(2));
			dao.configuraProtocollo(protocollo);
			
			controller.concludiProtocolliScaduti();
			
			assertNull(dao.trovaProtocolloAttivo(utenteTest.getUsername()));
		}
		
		@Test
		@DisplayName("Configura una PrEP attiva con orario e verifica che vengano programmati gli SMS")
		void testConfiguraPrEPProgrammaSms() {
			fakeUtente("Utente4", SessoBiologico.FEMMINILE);
			ProtocolloPrEPBean bean = new ProtocolloPrEPBean();
			bean.setDataInizio(LocalDate.now());
			bean.setTipoPrEP(TipologiaPrEP.ON_DEMAND);
			bean.setStatoPrEP(true);
			bean.setOrario(LocalTime.of(10, 0));
			
			controller.configuraPrEP(bean);
			
			assertFalse(Storage.getInstance().getSms().isEmpty());
			
		}
}
