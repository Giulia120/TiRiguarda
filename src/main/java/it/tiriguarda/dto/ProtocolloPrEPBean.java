package it.tiriguarda.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;

import it.tiriguarda.domain.TipologiaPrEP;
import it.tiriguarda.exception.DataFuturaException;
import it.tiriguarda.exception.DatiIncompletiException;

public class ProtocolloPrEPBean {
	private TipologiaPrEP tipoPrEP;
	private LocalDate dataInizio;
	private boolean statoPrEP;
	private LocalDate dataFine;
	private LocalTime orario;
	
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
		controllaData(dataInizio);
		this.dataInizio = dataInizio;
	}
	
	public Boolean getStatoPrEP() {
		return statoPrEP;
	}
	
	public void setStatoPrEP(Boolean statoPrEP) {
		this.statoPrEP = statoPrEP;
	}
	
	public LocalDate getDataFine() {
		return dataFine;
	}
	
	public void setDataFine(LocalDate dataFine) {
		if(dataFine != null) {
			controllaData(dataFine);
			controllaCoerenza(dataInizio, dataFine);
		}
		this.dataFine = dataFine;
	}
	
	public LocalTime getOrario() {
		return orario;
	}
	
	public void setOrario(LocalTime orario) {
		this.orario = orario;
	}
	
	private void controllaData(LocalDate data) {
		if (data == null) {
			throw new DatiIncompletiException("Devi inserire la data!");
		}
		if (data.isAfter(LocalDate.now(ZoneId.systemDefault()))){
			throw new DataFuturaException();
		}
	}
	
	private void controllaCoerenza(LocalDate dataI, LocalDate dataF) {
		if (dataI.isAfter(dataF)) {
			throw new DatiIncompletiException("La data di fine dev'essere postuma alla data di inizio!");
		}
	}
	
}