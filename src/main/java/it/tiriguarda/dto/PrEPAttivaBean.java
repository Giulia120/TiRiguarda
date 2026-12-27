package it.tiriguarda.dto;

import java.time.LocalDate;

import it.tiriguarda.domain.TipologiaPrEP;

public class PrEPAttivaBean {
	private TipologiaPrEP tipoPrEP;
	private LocalDate dataInizio;
	
	public TipologiaPrEP getTipoPrEP() {
		return tipoPrEP;
	}
	public void setTipoPrEP(TipologiaPrEP tipoPrEP) {
		this.tipoPrEP = tipoPrEP;
	}
	public LocalDate getDataInizio() {
		return dataInizio;
	}
	public void setDataInizio(LocalDate dataInizio) {
		this.dataInizio = dataInizio;
	} 
	
}
