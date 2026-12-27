package it.tiriguarda.controller.app;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;
import java.util.logging.Logger;

import it.tiriguarda.dao.DAOFactory;
import it.tiriguarda.dao.ProtocolloPrEPDAO;
import it.tiriguarda.domain.ProtocolloPrEP;
import it.tiriguarda.domain.ProtocolloPrEPDaily;
import it.tiriguarda.domain.ProtocolloPrEPOnDemand;
import it.tiriguarda.domain.SessoBiologico;
import it.tiriguarda.domain.StatoSms;
import it.tiriguarda.domain.TipoSms;
import it.tiriguarda.domain.TipologiaPrEP;
import it.tiriguarda.domain.Utente;
import it.tiriguarda.dto.ProtocolloPrEPBean;
import it.tiriguarda.dto.SmsBean;
import it.tiriguarda.exception.ProtocolloAttivoException;
import it.tiriguarda.exception.UtenteNonLoggatoException;
import it.tiriguarda.service.SessionManager;

public class PrEPAppController {
	private static final Logger logger = Logger.getLogger(PrEPAppController.class.getName());
	
	public void configuraPrEP(ProtocolloPrEPBean bean) {
		Utente utente = SessionManager.getInstance().getUtenteLoggato();
		if (utente == null) {
	        throw new UtenteNonLoggatoException();
	    }
		
		SessoBiologico sesso = utente.getSessoBiologico();
		
		String userUtente = utente.getUsername();
		
		String idProtocollo = UUID.randomUUID().toString();
		
		ProtocolloPrEP protocollo;
		
		if(bean.getTipoPrEP() == TipologiaPrEP.ON_DEMAND) {
			protocollo = new ProtocolloPrEPOnDemand(idProtocollo, userUtente, bean.getDataInizio(), bean.getStatoPrEP(), bean.getDataFine());
			
			if(bean.getStatoPrEP()) {
				((ProtocolloPrEPOnDemand) protocollo).aggiornaDataFine(bean.getDataInizio(), sesso);
			}
		} else {
			protocollo = new ProtocolloPrEPDaily(idProtocollo, userUtente, bean.getDataInizio(), bean.getStatoPrEP(), bean.getDataFine());
		}
		
		controlloSovrapposizione(userUtente, protocollo.getDataInizio(), protocollo.getDataFine());
		
		DAOFactory factory = DAOFactory.getDAOFactory();
		ProtocolloPrEPDAO dao = factory.createProtocolloPrEPDAO();
		dao.configuraProtocollo(protocollo);
		logger.info("Protocollo1 registrato con successo.");
		
		if(protocollo.getStatoPrEP() && bean.getOrario() != null) {
			programmaSmsPrEP(protocollo, bean.getOrario(), sesso);
			logger.info("Promemoria per protocollo programmati con successo.");
		}
		
	}
	
	private void controlloSovrapposizione(String utente, LocalDate dataInizio, LocalDate dataFine) {
		
		DAOFactory factory = DAOFactory.getDAOFactory();
		ProtocolloPrEPDAO dao = factory.createProtocolloPrEPDAO();
		List<ProtocolloPrEP> protocolli = dao.riepilogoPrEP(utente, LocalDate.of(2000, 1, 1));
		for(ProtocolloPrEP p: protocolli) {
			if(p.controlloSovrapposizioni(dataInizio, dataFine)) {
				throw new ProtocolloAttivoException();
			}
		}
	}
	
	private void programmaSmsPrEP(ProtocolloPrEP protocollo, LocalTime ora, SessoBiologico sesso) {
		SmsBean smsBean = new SmsBean();
		
		smsBean.setTesto("Ricordati di assumere la PrEP!");
		
		smsBean.setStato(StatoSms.DA_INVIARE);
		
		
		if(protocollo.getTipoPrEP() == TipologiaPrEP.DAILY) {
			smsBean.setTipo(TipoSms.PREP_DAILY);
		}
		else {
			smsBean.setTipo(TipoSms.PREP_OD);
		}
		
		List<LocalDateTime> promemoria = protocollo.calcolaGiorniPromemoria(protocollo.getDataInizio(), ora, sesso);
		
		//ciclo for crea bean con diversa data di sepdizione per ogni giorni promemoria di calcolaprom
		GestioneSmsAppController controller = new GestioneSmsAppController();
		for(LocalDateTime p: promemoria) {
			smsBean.setDataSpedizione(p);
			controller.programmaSms(smsBean);
		}
	}
	
	public void concludiProtocolliScaduti() {
		Utente utente = SessionManager.getInstance().getUtenteLoggato();
		if (utente == null) {
	        throw new UtenteNonLoggatoException();
	    }
		
		DAOFactory factory = DAOFactory.getDAOFactory();
		ProtocolloPrEPDAO dao = factory.createProtocolloPrEPDAO();
		
		ProtocolloPrEP protocollo = dao.trovaProtocolloAttivo(utente.getUsername());
		
		if(protocollo instanceof ProtocolloPrEPOnDemand onDemand && onDemand.verificaScadenza()) {
			protocollo.setStatoPrEP(false);
			dao.annullaScaduto(protocollo);
		}
	}
}
