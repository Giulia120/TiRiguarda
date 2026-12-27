package it.tiriguarda.controller.graphic;


import java.time.LocalTime;
import java.time.format.DateTimeParseException;

import it.tiriguarda.controller.app.PrEPAppController;
import it.tiriguarda.dto.ProtocolloPrEPBean;
import it.tiriguarda.exception.DatabaseNonRaggiungibileException;
import it.tiriguarda.exception.DatiIncompletiException;
import it.tiriguarda.exception.ProtocolloAttivoException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TextField;

public class ConfiguraPromPrEPGraphicController {
	@FXML private CheckBox SMSCheckBox;
	
	@FXML private TextField OrarioPromField;
	
	@FXML private Button confermaButton;
	
	@FXML private Button backButton;
	
	private ProtocolloPrEPBean bean;
	
	public void inizializza(ProtocolloPrEPBean bean) {
		this.bean = bean;
	}
	
	@FXML public void initialize() {
        OrarioPromField.disableProperty().bind(SMSCheckBox.selectedProperty().not());
    }
	
	@FXML public void onConfermaPrEP() {
		try {
			if(SMSCheckBox.isSelected()) {
				String oraInserita = OrarioPromField.getText();
				
				LocalTime ora = LocalTime.parse(oraInserita.trim());
		        bean.setOrario(ora);
			}
			PrEPAppController controller = new PrEPAppController();
			controller.configuraPrEP(bean);
			ViewDispatcher.mostraSuccesso("PrEP memorizzata con successo");
			
		}catch(ProtocolloAttivoException e) {
			 ViewDispatcher.mostraErrore(e.getMessage());
		}catch(DatiIncompletiException e) {
			ViewDispatcher.mostraErrore(e.getMessage());
		}catch(DateTimeParseException e) {
			ViewDispatcher.mostraErrore("Formato orario non valido.\n(Formato richiesto: HH:MM)");
		}catch (DatabaseNonRaggiungibileException e) {
			ViewDispatcher.mostraErroreCriticoEChiudi(e.getMessage());
       }
	}
	
	
	@FXML public void onBackButton(ActionEvent event) {
		ViewDispatcher.mostraConfiguraPrEP();
	 }
}
