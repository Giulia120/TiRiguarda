package it.tiriguarda.logic.observer;

import java.time.LocalDateTime;
import java.util.List;

import it.tiriguarda.controller.app.GestioneSmsAppController;
import it.tiriguarda.controller.app.RegistraRapportoAppController;
import it.tiriguarda.dao.DAOFactory;
import it.tiriguarda.dao.ProtocolloPrEPDAO;
import it.tiriguarda.dao.SmsDAO;
import it.tiriguarda.domain.ProtocolloPrEP;
import it.tiriguarda.domain.ProtocolloPrEPOnDemand;
import it.tiriguarda.domain.Rapporto;
import it.tiriguarda.domain.Sms;
import it.tiriguarda.domain.StatoSms;
import it.tiriguarda.domain.TipoSms;
import it.tiriguarda.domain.Utente;
import it.tiriguarda.dto.SmsBean;

public class RicalcoloSMSPrEP implements NuovoRapportoObserver {
	private RegistraRapportoAppController subject;
	private Utente utente;
	private Rapporto nuovoRapporto;

    public RicalcoloSMSPrEP(RegistraRapportoAppController subject) {
        this.subject = subject;
        this.subject.attach(this);
    }
    
    @Override
    public void update() {
    	this.utente = subject.getUtenteRapportoSalvato();
    	this.nuovoRapporto = subject.getUltimoRapportoSalvato();
    	
    	ProtocolloPrEPDAO daoProtocollo = DAOFactory.getDAOFactory().createProtocolloPrEPDAO();
        ProtocolloPrEP protocollo = daoProtocollo.trovaProtocolloAttivo(utente.getUsername());
        
        if (protocollo instanceof ProtocolloPrEPOnDemand onDemand) {
        	onDemand = (ProtocolloPrEPOnDemand) protocollo;
        	onDemand.aggiornaDataFine(nuovoRapporto.getData(), utente.getSessoBiologico());
        
            daoProtocollo.aggiornaProtocollo(onDemand);
            
            SmsDAO daoSms = DAOFactory.getDAOFactory().createSmsDAO();
            Sms smsProgrammati = daoSms.recuperaSms(utente.getUsername(), TipoSms.PREP_OD);
            
            if(smsProgrammati != null) {
            	 GestioneSmsAppController smsController = new GestioneSmsAppController();
                 smsController.cancellaSmsProgrammati(utente.getUsername(), TipoSms.PREP_OD);
                 
                 List<LocalDateTime> date = onDemand.calcolaGiorniPromemoria(nuovoRapporto.getData(), smsProgrammati.getDataSpedizione().toLocalTime(), utente.getSessoBiologico());
                 
                 for (LocalDateTime data : date) {
                     SmsBean bean = new SmsBean();
                     bean.setTesto("Ricordati di assumere la PrEP");
                     bean.setDataSpedizione(data);
                     bean.setStato(StatoSms.DA_INVIARE);
                     bean.setTipo(TipoSms.PREP_OD);
                     smsController.programmaSms(bean);
                 }
            }
        }
  }
    /*public void update() {
        this.utente = subject.getUtenteRapportoSalvato();
        this.nuovoRapporto = subject.getUltimoRapportoSalvato();
        
        ProtocolloPrEPDAO dao = DAOFactory.getDAOFactory().createProtocolloPrEPDAO();
        ProtocolloPrEP protocollo = dao.trovaProtocolloAttivo(utente.getUsername());

        if (protocollo instanceof ProtocolloPrEPOnDemand onDemand) {
        	onDemand = (ProtocolloPrEPOnDemand) protocollo;
        	onDemand.aggiornaDataFine(nuovoRapporto.getData(), utente.getSessoBiologico());
        
            dao.aggiornaProtocollo(onDemand);
        	
        	GestioneSmsAppController smsController = new GestioneSmsAppController();
            smsController.cancellaSmsProgrammati(utente.getUsername(), TipoSms.PREP_OD);
            
        	List<LocalDateTime> date = onDemand.calcolaGiorniPromemoria(nuovoRapporto.getData(), protocollo.getOra(), utente.getSessoBiologico());
        	
            for (LocalDateTime data : date) {
                SmsBean bean = new SmsBean();
                bean.setTesto("Ricordati di assumere la PrEP");
                bean.setDataSpedizione(data);
                bean.setStato(StatoSms.DA_INVIARE);
                bean.setTipo(TipoSms.PREP_OD);
                smsController.programmaSms(bean);
            }
        }
    }*/
}
