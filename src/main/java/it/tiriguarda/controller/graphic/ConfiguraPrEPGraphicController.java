package it.tiriguarda.controller.graphic;

import it.tiriguarda.domain.TipologiaPrEP;
import it.tiriguarda.dto.ProtocolloPrEPBean;
import it.tiriguarda.exception.DatabaseNonRaggiungibileException;
import it.tiriguarda.exception.DatiIncompletiException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.RadioButton;

public class ConfiguraPrEPGraphicController {
	
	@FXML private RadioButton onDemandRadio;
	
	@FXML private RadioButton dailyRadio;
	
	@FXML private DatePicker dataInizioPrEPPicker;
	
	@FXML private Button confermaButton;
	
	@FXML private Button backButton;
	
	@FXML private CheckBox oldPrepCheckBox;
	

	@FXML public void onConfermaPrEP() {
		 try {
			 ProtocolloPrEPBean bean = new ProtocolloPrEPBean();
			 if(onDemandRadio.isSelected()) {
				 bean.setTipoPrEP(TipologiaPrEP.ON_DEMAND);
			 }else {
				 bean.setTipoPrEP(TipologiaPrEP.DAILY);
			 }
			 
			 bean.setDataInizio(dataInizioPrEPPicker.getValue());
			 
			 if (oldPrepCheckBox.isSelected()) {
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
