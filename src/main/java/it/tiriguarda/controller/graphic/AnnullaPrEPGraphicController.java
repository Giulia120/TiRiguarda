package it.tiriguarda.controller.graphic;

import java.time.format.DateTimeFormatter;

import it.tiriguarda.controller.app.AnnullaPrEPAppController;
import it.tiriguarda.dto.PrEPAttivaBean;
import it.tiriguarda.exception.DatabaseNonRaggiungibileException;
import it.tiriguarda.exception.UtenteNonLoggatoException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

public class AnnullaPrEPGraphicController {
	
	@FXML private Button siConfermaAnnullamento;
	@FXML private Button noConfermaAnnullamento;
	@FXML private Button backButton;
	@FXML private Label TipoPrEPLabel;
	@FXML private Label DataPrEPLabel;
	
	private PrEPAttivaBean beanInSospeso;
	
	@FXML
	public void inizializza(PrEPAttivaBean bean) {
	    this.beanInSospeso = bean;
	    TipoPrEPLabel.setText(bean.getTipoPrEP().toString().replace("_", " "));
	    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
		String dataFormattata = bean.getDataInizio().format(formatter);
		DataPrEPLabel.setText(dataFormattata);
	}
	
	@FXML
	public void onConfermaAnnullamento(ActionEvent event) {
		try{
			AnnullaPrEPAppController controller = new AnnullaPrEPAppController();
			controller.annullaPrEP();
		    ViewDispatcher.mostraSuccesso("PrEP annullata con successo!");
		    } catch (DatabaseNonRaggiungibileException e) {
		    	ViewDispatcher.mostraErroreCriticoEChiudi(e.getMessage());
		    } catch (UtenteNonLoggatoException e) {
		    	ViewDispatcher.mostraErrore(e.getMessage());
                ViewDispatcher.mostraLogin();
		    }
	}
	@FXML
	public void onNoConfermaAnnullamento(ActionEvent event){
		ViewDispatcher.mostraMenuPrincipale();
	}
	
	@FXML
	public void onBackButton(ActionEvent event){
		ViewDispatcher.mostraPrEP();
	}
}
