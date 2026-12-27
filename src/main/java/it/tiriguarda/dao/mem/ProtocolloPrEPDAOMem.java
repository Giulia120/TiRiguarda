package it.tiriguarda.dao.mem;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import it.tiriguarda.dao.ProtocolloPrEPDAO;
import it.tiriguarda.domain.ProtocolloPrEP;

public class ProtocolloPrEPDAOMem implements ProtocolloPrEPDAO{
	
	private static List<ProtocolloPrEP> protocolliInMemoria = Storage.getInstance().getProtocolli();
	
	@Override
	public ProtocolloPrEP trovaProtocolloAttivo(String username) {
		for (ProtocolloPrEP p : protocolliInMemoria) {
			if (p.getUtente().equals(username) && p.getStatoPrEP()) {
				return p;
			}
		}
		return null;
	}
	@Override
	public void configuraProtocollo(ProtocolloPrEP protocolloPrEP) {
		protocolliInMemoria.add(protocolloPrEP);
	}
	
	@Override
	public void aggiornaProtocollo(ProtocolloPrEP protocolloPrEP) {
	    for (ProtocolloPrEP p : protocolliInMemoria) {
	        if (p.getIdProtocollo().equals(protocolloPrEP.getIdProtocollo())) {
	            p.setDataFine(protocolloPrEP.getDataFine());
	            break;
	        }
	    }
	}
	
	@Override
	public void annullaStatoProtocollo(ProtocolloPrEP protocolloPrEP) {
		for (ProtocolloPrEP p : protocolliInMemoria) {
		
		if (p.getIdProtocollo().equals(protocolloPrEP.getIdProtocollo())) {
			p.setStatoPrEP(false);
			p.setDataFine(LocalDate.now(ZoneId.systemDefault()));
            break;
        	}
		}
	
	}
	
	@Override
    public List<ProtocolloPrEP> riepilogoPrEP(String utente, LocalDate data) {
		List<ProtocolloPrEP> protocolli = new ArrayList<>();
	    for (ProtocolloPrEP p : protocolliInMemoria) {
	    	boolean stessoUtente = p.getUtente() != null && p.getUtente().equals(utente);
            boolean dataValida = !p.getDataInizio().isBefore(data);
	        if (stessoUtente && dataValida) {
	            protocolli.add(p);
	        }
	    }
	    return protocolli;
    }
	
	
	@Override
	public boolean esisteProtocollo(String utente, LocalDate data) {
	    for (ProtocolloPrEP p : protocolliInMemoria) {
	        boolean stessoUtente = p.getUtente() != null && p.getUtente().equals(utente);
	        boolean dataInizioValida = !p.getDataInizio().isAfter(data);
	        boolean dataFineValida = p.getDataFine() == null || !p.getDataFine().isBefore(data);
	        if (stessoUtente && dataInizioValida && dataFineValida) {
	            return true;
	        }
	    }
	    return false;
	}
	
	@Override
	public void annullaScaduto(ProtocolloPrEP protocollo) {
	    for (ProtocolloPrEP p : protocolliInMemoria) {
	        if (p.getIdProtocollo().equals(protocollo.getIdProtocollo())) {
	            p.setStatoPrEP(false);
	            break;
	        }
	    }
	}
}
