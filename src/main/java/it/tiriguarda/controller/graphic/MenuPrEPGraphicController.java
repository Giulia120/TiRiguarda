package it.tiriguarda.controller.graphic;

import it.tiriguarda.controller.app.AnnullaPrEPAppController;
import it.tiriguarda.dto.PrEPAttivaBean;
import it.tiriguarda.exception.AnnullamentoPrEPException;
import it.tiriguarda.exception.DatabaseNonRaggiungibileException;
import it.tiriguarda.exception.UtenteNonLoggatoException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;

public class MenuPrEPGraphicController {
	
	@FXML private Button configuraButton;

	@FXML private Button annullaButton;
	
	@FXML private Button menuPrincipale;
	
	@FXML public void onConfigura(ActionEvent event) {
		ViewDispatcher.mostraConfiguraPrEP();
	}
	
	@FXML public void onAnnullaPrEP(ActionEvent event) {
		try {
			AnnullaPrEPAppController controller = new AnnullaPrEPAppController();
			PrEPAttivaBean bean = controller.ottieniPrEPAttiva();
			ViewDispatcher.mostraConfermaAnnullamento(bean);
		}catch(AnnullamentoPrEPException e) {
			ViewDispatcher.mostraErrore(e.getMessage());
		}catch(UtenteNonLoggatoException e) {
			ViewDispatcher.mostraErrore(e.getMessage());
			ViewDispatcher.mostraLogin();
		}catch (DatabaseNonRaggiungibileException e) {
	        	ViewDispatcher.mostraErroreCriticoEChiudi(e.getMessage());
	        }
	}
	
	@FXML public void onMenuPrincipale(ActionEvent event) {
		ViewDispatcher.mostraMenuPrincipale();
	}
}
	
