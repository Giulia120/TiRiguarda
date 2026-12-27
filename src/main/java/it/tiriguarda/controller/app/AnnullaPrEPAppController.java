package it.tiriguarda.controller.app;

import java.util.logging.Logger;

import it.tiriguarda.dao.DAOFactory;
import it.tiriguarda.dao.ProtocolloPrEPDAO;
import it.tiriguarda.dao.SmsDAO;
import it.tiriguarda.domain.ProtocolloPrEP;
import it.tiriguarda.domain.TipoSms;
import it.tiriguarda.domain.TipologiaPrEP;
import it.tiriguarda.domain.Utente;
import it.tiriguarda.dto.PrEPAttivaBean;
import it.tiriguarda.exception.AnnullamentoPrEPException;
import it.tiriguarda.exception.UtenteNonLoggatoException;
import it.tiriguarda.service.SessionManager;

public class AnnullaPrEPAppController {
	private static final Logger logger = Logger.getLogger(AnnullaPrEPAppController.class.getName());
	
	public PrEPAttivaBean ottieniPrEPAttiva() {
		Utente utente = SessionManager.getInstance().getUtenteLoggato();
		if (utente == null) {
	        throw new UtenteNonLoggatoException();
	    }
		
		ProtocolloPrEP prepAttiva = recuperaProtocolloAttivo(utente);
		if (prepAttiva == null) {
			throw new AnnullamentoPrEPException();
		}
		
		PrEPAttivaBean bean = new PrEPAttivaBean();
		bean.setTipoPrEP(prepAttiva.getTipoPrEP());
		bean.setDataInizio(prepAttiva.getDataInizio());
		return bean;
	}
	
	public void annullaPrEP() {
		Utente utente = SessionManager.getInstance().getUtenteLoggato();
		if (utente == null) {
	        throw new UtenteNonLoggatoException();
	    }
		//recuoer prep
		ProtocolloPrEP prep = recuperaProtocolloAttivo(utente);
		
		//Annullamento del protocollo nel protocollo
		annullaDAO(prep);
		
		//Annulla sms
		annullaSMS(prep, utente);
	}
	
	private ProtocolloPrEP recuperaProtocolloAttivo(Utente utente) {
		DAOFactory factory = DAOFactory.getDAOFactory();
		ProtocolloPrEPDAO dao = factory.createProtocolloPrEPDAO();
		ProtocolloPrEP prepAttiva = dao.trovaProtocolloAttivo(utente.getUsername());
		return prepAttiva;
	}
	
	private void annullaDAO(ProtocolloPrEP prep) {
		prep.annulla();
		DAOFactory factory = DAOFactory.getDAOFactory();
		ProtocolloPrEPDAO daoPrEP = factory.createProtocolloPrEPDAO();
		daoPrEP.annullaStatoProtocollo(prep);
	}
	
	private void annullaSMS(ProtocolloPrEP prep, Utente utente) {
		DAOFactory factory = DAOFactory.getDAOFactory();
		SmsDAO smsDAO = factory.createSmsDAO();

		if(prep.getTipoPrEP() == TipologiaPrEP.DAILY) {
		    smsDAO.eliminaSmsProgrammati(utente.getUsername(), TipoSms.PREP_DAILY);
		}
		else {
		    smsDAO.eliminaSmsProgrammati(utente.getUsername(), TipoSms.PREP_OD);
		}
		logger.info("Eliminati promemoria per il protocollo PrEP.");
	}
}
