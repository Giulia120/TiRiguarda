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
			
			if(bean.getStatoPrEP() == true) {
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
		//logger.info("Promemoria per protocollo programmati con successo.");
	}
	
	private void controlloSovrapposizione(String utente, LocalDate dataInizio, LocalDate dataFine) {
		System.out.println("[DEBUG] controlloSovrapposizione - dataInizio ricevuta: " + dataInizio);
	    System.out.println("[DEBUG] controlloSovrapposizione - dataFine ricevuta: " + dataFine);
		
		DAOFactory factory = DAOFactory.getDAOFactory();
		ProtocolloPrEPDAO dao = factory.createProtocolloPrEPDAO();
		List<ProtocolloPrEP> protocolli = dao.riepilogoPrEP(utente, LocalDate.of(2000, 1, 1));
		for(ProtocolloPrEP p: protocolli) {
			System.out.println("[DEBUG] Protocollo esistente trovato - Inizio: " + p.getDataInizio() + ", Fine: " + p.getDataFine());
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
	/*public void configuraPrEP(ProtocolloPrEPBean bean) {
	
		Utente utente = SessionManager.getInstance().getUtenteLoggato();
		if (utente == null) {
	        throw new UtenteNonLoggatoException();
	    }
		
		DAOFactory factory = DAOFactory.getDAOFactory();
		ProtocolloPrEPDAO dao = factory.createProtocolloPrEPDAO();
		
		if(dao.esisteProtocollo(utente.getUsername(), bean.getDataInizio())) {
			throw new ProtocolloAttivoException();
		}
		ProtocolloPrEP protocollo = creaProtocolloPrEP(bean, utente);
		if(protocollo.getDataFine() != null && protocollo.getDataFine().isBefore(LocalDate.now(ZoneId.systemDefault()))) {
			logger.info("Il protocollo inserito ha data di fine nel passato, viene ragistrato come non attivo.");
			
			utente.setProtocolloAttivo(null);
			protocollo.setStatoPrEP(false);
		}else {
			utente.setProtocolloAttivo(protocollo.getTipoPrEP());
			UtenteDAO daoUtente = factory.createUtenteDAO();
			daoUtente.aggiornaProtocolloAttivo(utente);
			logger.info("Protocollo attivo registrato con successo.");
		}
		dao.configuraProtocollo(protocollo);
		logger.info("Protocollo registrato con successo.");
		}
	
	public void configuraVecchiaPrEP(OldProtocolloPrEPBean bean) {
		Utente utente = SessionManager.getInstance().getUtenteLoggato();
		if (utente == null) {
	        throw new UtenteNonLoggatoException();
	    }
		
		DAOFactory factory = DAOFactory.getDAOFactory();
		ProtocolloPrEPDAO dao = factory.createProtocolloPrEPDAO();
		
		ProtocolloPrEP oldProtocollo;
	
		String idProtocollo = UUID.randomUUID().toString();
        boolean statoPrEP = false; 
        
        if(bean.getTipoPrEP() == TipologiaPrEP.DAILY) {
        	oldProtocollo = new ProtocolloPrEPDaily(idProtocollo, utente.getUsername(), bean.getDataInizio(), bean.getDataFine(), statoPrEP);
        } else {
        	oldProtocollo = new ProtocolloPrEPOnDemand(idProtocollo, utente.getUsername(), bean.getDataInizio(), bean.getDataFine(), statoPrEP);
        }
		
		dao.configuraProtocollo(oldProtocollo);
		logger.info("Protocollo registrato con successo.");
	}
	
	private ProtocolloPrEP creaProtocolloPrEP(ProtocolloPrEPBean bean, Utente utente) {
		String idProtocollo = UUID.randomUUID().toString();
		
		if(bean.getTipoPrEP() == TipologiaPrEP.DAILY) {
            ProtocolloPrEPDaily protocolloDaily = new ProtocolloPrEPDaily(idProtocollo, utente.getUsername(), bean.getDataInizio(), true, bean.getOrario());
            utente.setProtocolloAttivo(TipologiaPrEP.DAILY);
            return protocolloDaily;
        } else {
            ProtocolloPrEPOnDemand protocolloOnD = new ProtocolloPrEPOnDemand(idProtocollo, utente.getUsername(), bean.getDataInizio(), true, bean.getOrario());
            protocolloOnD.aggiornaDataFine(bean.getDataInizio(), utente.getSessoBiologico());
            if (protocolloOnD.getDataFine().isAfter(LocalDate.now(ZoneId.systemDefault()))) {
                utente.setProtocolloAttivo(TipologiaPrEP.ON_DEMAND);
            }
            return protocolloOnD;
        }
	}*/
		
}
