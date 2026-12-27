package it.tiriguarda.controller.cli;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

import it.tiriguarda.controller.app.PrEPAppController;
import it.tiriguarda.dto.ProtocolloPrEPBean;
import it.tiriguarda.exception.DataFuturaException;
import it.tiriguarda.exception.DatabaseNonRaggiungibileException;
import it.tiriguarda.exception.DatiIncompletiException;
import it.tiriguarda.exception.ProtocolloAttivoException;

public class ConfiguraOldPrEPCLIController {
	
	public void avviaConfigurazione(ProtocolloPrEPBean bean, Scanner scanner) {
		boolean completato = false;
		while (!completato) {
			ViewCLI.stampaTitolo("REGISTRA PrEP CONCLUSA");
			
			LocalDate dataFine = leggiData(scanner);
			if (dataFine == null) {
				return;
			}
			
			try {
				bean.setDataFine(dataFine);

				PrEPAppController controller = new PrEPAppController();
				controller.configuraPrEP(bean);
				ViewCLI.stampaSuccesso(scanner);
				completato = true;
			} catch (ProtocolloAttivoException e) {
				ViewCLI.stampaErrore(e.getMessage());
				completato = true;
			} catch (DatiIncompletiException | DataFuturaException e) {
				ViewCLI.stampaErrore(e.getMessage());
			} catch (DatabaseNonRaggiungibileException e) {
				ViewCLI.stampaErroreCriticoEChiudi(e.getMessage());
				throw e;
			}
		}
	}
	
	private static LocalDate leggiData(Scanner scanner) {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
		
		while (true) {
			System.out.print("Inserisci la data di fine [gg/mm/aaaa]: ");
			String input = scanner.nextLine();
			
			if (input.equalsIgnoreCase("q")) {
				return null;
			}
			
			try {
				return LocalDate.parse(input, formatter);
			} catch (DateTimeParseException e) {
				System.out.println("Formato o data non valido! Usa gg/mm/aaaa.");
			}
		}
	}
}