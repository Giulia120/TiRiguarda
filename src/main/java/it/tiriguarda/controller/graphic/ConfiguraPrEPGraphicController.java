package it.tiriguarda.controller.graphic;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;

import it.tiriguarda.controller.app.PrEPAppController;
import it.tiriguarda.domain.TipologiaPrEP;
import it.tiriguarda.dto.ProtocolloPrEPBean;
import it.tiriguarda.exception.DatabaseNonRaggiungibileException;
import it.tiriguarda.exception.DatiIncompletiException;
import it.tiriguarda.exception.ProtocolloAttivoException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.RadioButton;

public class ConfiguraPrEPGraphicController {
	private TipologiaPrEP tipoPrEP;
	
	@FXML private RadioButton OnDemandRadio;
	
	@FXML private RadioButton DailyRadio;
	
	@FXML private DatePicker dataInizioPrEPPicker;
	
	@FXML private Button confermaButton;
	
	@FXML private Button backButton;
	
	@FXML private CheckBox OldPrepCheckBox;
	

	@FXML public void onConfermaPrEP() {
		 try {
			 ProtocolloPrEPBean bean = new ProtocolloPrEPBean();
			 if(OnDemandRadio.isSelected()) {
				 bean.setTipoPrEP(TipologiaPrEP.ON_DEMAND);
			 }else {
				 bean.setTipoPrEP(TipologiaPrEP.DAILY);
			 }
			 
			 bean.setDataInizio(dataInizioPrEPPicker.getValue());
			 
			 if (OldPrepCheckBox.isSelected()) {
				 bean.setStatoPrEP(true);
				 ViewDispatcher.mostraSchermataSmsPrEP(bean);
			 } else {
				 bean.setStatoPrEP(false);
				 ViewDispatcher.mostraSchermataOldPrEP(bean);
			 }
		}catch(DatiIncompletiException e) {
			ViewDispatcher.mostraErrore(e.getMessage());
		}catch (DatabaseNonRaggiungibileException e) {
        	ViewDispatcher.mostraErroreCriticoEChiudi(e.getMessage());
        }
	}
	
	
	@FXML public void onBackButton(ActionEvent event) {
		ViewDispatcher.mostraPrEP();
	 }
	
}
