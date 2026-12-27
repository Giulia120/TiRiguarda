package it.tiriguarda.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

public class ProtocolloPrEPDaily extends ProtocolloPrEP{
	
	public ProtocolloPrEPDaily(String idProtocollo, String utente, LocalDate dataInizio, boolean statoPrEP, LocalDate dataFine) {
		super(idProtocollo, utente, TipologiaPrEP.DAILY, dataInizio, statoPrEP, dataFine);
		
	}
	
    @Override
    public List<LocalDateTime> calcolaGiorniPromemoria(LocalDate dataInizio, LocalTime ora, SessoBiologico sesso) {
    	List<LocalDateTime> promemoria = new ArrayList<>();
    	
    	LocalDateTime oggi = LocalDateTime.now(ZoneId.systemDefault());
    	LocalDateTime primoProm = LocalDateTime.of(dataInizio, ora);
    	
    	while (!primoProm.isAfter(oggi)) {
            primoProm = primoProm.plusDays(1);
        }
    	promemoria.add(primoProm);
        return promemoria;
    }
}
