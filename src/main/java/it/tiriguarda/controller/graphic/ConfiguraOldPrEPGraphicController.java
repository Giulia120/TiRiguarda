package it.tiriguarda.controller.graphic;

import it.tiriguarda.controller.app.PrEPAppController;
import it.tiriguarda.dto.ProtocolloPrEPBean;
import it.tiriguarda.exception.DatabaseNonRaggiungibileException;
import it.tiriguarda.exception.DatiIncompletiException;
import it.tiriguarda.exception.ProtocolloAttivoException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;

public class ConfiguraOldPrEPGraphicController {
	
	@FXML private DatePicker dataFinePrEPPicker;
	
	@FXML private Button confermaButton;
	
	@FXML private Button backButton;
	
	private ProtocolloPrEPBean bean;
	
	public void inizializza(ProtocolloPrEPBean bean) {
		this.bean = bean;
	}
	
	@FXML public void onConfermaPrEP() {
		try {
			 
			bean.setDataFine(dataFinePrEPPicker.getValue());
			 
			PrEPAppController controller = new PrEPAppController();
			controller.configuraPrEP(bean);
			ViewDispatcher.mostraSuccesso("PrEP configurata con successo!");
			
		}catch(ProtocolloAttivoException e) {
			 ViewDispatcher.mostraErrore(e.getMessage());
		}catch(DatiIncompletiException e) {
			ViewDispatcher.mostraErrore(e.getMessage());
		}catch (DatabaseNonRaggiungibileException e) {
       	ViewDispatcher.mostraErroreCriticoEChiudi(e.getMessage());
       }
	}
	
	
	@FXML public void onBackButton(ActionEvent event) {
		ViewDispatcher.mostraConfiguraPrEP();
	 }
}
