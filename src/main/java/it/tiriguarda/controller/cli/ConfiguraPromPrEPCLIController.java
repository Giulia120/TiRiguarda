package it.tiriguarda.controller.cli;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

import it.tiriguarda.controller.app.PrEPAppController;
import it.tiriguarda.dto.ProtocolloPrEPBean;
import it.tiriguarda.exception.DatabaseNonRaggiungibileException;
import it.tiriguarda.exception.DatiIncompletiException;
import it.tiriguarda.exception.ProtocolloAttivoException;

public class ConfiguraPromPrEPCLIController {
	public void avvia(ProtocolloPrEPBean bean, Scanner scanner) {
		boolean completato = false;
		while(!completato) {
			ViewCLI.stampaMessaggio("Vuoi attivare i promemoria SMS? [si/no]: ");
			String risposta = scanner.nextLine().trim();

			if (risposta.equalsIgnoreCase("q")) {
				return;
			}

			if (risposta.equalsIgnoreCase("si")) {
				LocalTime ora = leggiOrario(scanner);
				if (ora == null) {
					return;
				}
				bean.setOrario(ora);
			} else if (!risposta.equalsIgnoreCase("no")) {
				ViewCLI.stampaErrore("Risposta non valida. Inserisci 'si' o 'no'.");
				continue;
			}
			try {
				PrEPAppController controller = new PrEPAppController();
				controller.configuraPrEP(bean);
				ViewCLI.stampaSuccesso(scanner);
				completato = true;
			} catch (ProtocolloAttivoException e) {
				ViewCLI.stampaErrore(e.getMessage());
				completato = true;
			} catch (DatiIncompletiException e) {
				ViewCLI.stampaErrore(e.getMessage());
			} catch (DatabaseNonRaggiungibileException e) {
				ViewCLI.stampaErroreCriticoEChiudi(e.getMessage());
				throw e;
			}
		}
	}
	
	private LocalTime leggiOrario(Scanner scanner) {
		while (true) {
			ViewCLI.stampaMessaggio("Inserisci l'orario dei promemoria [HH:mm]: ");
			String input = scanner.nextLine().trim();
			if (input.equalsIgnoreCase("q")) {
				return null;
			}
			try {
				return LocalTime.parse(input);
			} catch (DateTimeParseException e) {
				ViewCLI.stampaErrore("Formato orario non valido.\n(Formato richiesto: HH:mm)");
			}
		}
	}
}
	

