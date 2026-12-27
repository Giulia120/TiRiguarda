package it.tiriguarda.controller.cli;

import java.time.format.DateTimeFormatter;
import java.util.Scanner;

import it.tiriguarda.controller.app.AnnullaPrEPAppController;
import it.tiriguarda.dto.PrEPAttivaBean;
import it.tiriguarda.exception.AnnullamentoPrEPException;
import it.tiriguarda.exception.DatabaseNonRaggiungibileException;
import it.tiriguarda.exception.UtenteNonLoggatoException;


public class AnnullaPrEPCLIController {
	
	private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
	
	public boolean avvioAnnullamento(Scanner scanner) {
		try {
			AnnullaPrEPAppController controller = new AnnullaPrEPAppController();
			PrEPAttivaBean bean = controller.ottieniPrEPAttiva();
			return confermaAnnullamento(controller, bean, scanner);
		}catch(UtenteNonLoggatoException e) {
			ViewCLI.stampaErroreSistema(e.getMessage());
			throw e;
		}catch(AnnullamentoPrEPException e) {
			ViewCLI.stampaErrore(e.getMessage());
			return false;
		}catch(DatabaseNonRaggiungibileException e) {
	        ViewCLI.stampaErroreCriticoEChiudi(e.getMessage());
	        return false;
	    }
	}
		
	private boolean confermaAnnullamento(AnnullaPrEPAppController controller, PrEPAttivaBean bean, Scanner scanner) {
		ViewCLI.stampaTitolo("Annullamento PrEP");

		String tipoFormattato = bean.getTipoPrEP().toString().replace("_", " ");
		String dataFormattata = bean.getDataInizio().format(FORMATTER);
		ViewCLI.stampaMessaggio("Protocollo attivo: " + tipoFormattato + " (iniziato il " + dataFormattata + ")");
		ViewCLI.stampaMessaggio("Sei sicuro di voler annullare il tuo protocollo PrEP?");
		ViewCLI.stampaMessaggio("Rispondi [si/no]: ");

		String risposta = scanner.nextLine();
		if (risposta.equalsIgnoreCase("q")) {
			return false;
		}
		if (risposta.equalsIgnoreCase("si")) {
			try {
				controller.annullaPrEP();
				ViewCLI.stampaSuccesso(scanner);
				return true;
			} catch (DatabaseNonRaggiungibileException e) {
				ViewCLI.stampaErroreCriticoEChiudi(e.getMessage());
				return false;
			} catch (UtenteNonLoggatoException e) {
				ViewCLI.stampaErroreSistema(e.getMessage());
				throw e;
			}
		} else {
			ViewCLI.stampaMessaggio("Protocollo PrEP ancora attivo.");
			return false;
		}
	}
}
