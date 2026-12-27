package it.tiriguarda.controller.cli;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

import it.tiriguarda.domain.TipologiaPrEP;
import it.tiriguarda.dto.ProtocolloPrEPBean;
import it.tiriguarda.exception.DatabaseNonRaggiungibileException;
import it.tiriguarda.exception.DatiIncompletiException;

public class ConfiguraPrEPCLIController {
	
	public void avviaConfigurazione(Scanner scanner) {
		boolean completato = false;
		while (!completato) {
			ViewCLI.stampaTitolo("CONFIGURAZIONE PrEP");
			TipologiaPrEP tipo = leggiTipoPrEP(scanner);
			if (tipo == null) {
				return;
			}
			
			LocalDate dataInizio = leggiData(scanner);
			if (dataInizio == null) { 
				return;
			}
			
			String stato = leggiStatoPrEP(scanner);
			if ("INDIETRO".equals(stato)) {
			    return; 
			}
			boolean isAttiva = "SI".equals(stato);

			try {
			    ProtocolloPrEPBean bean = new ProtocolloPrEPBean();
			    bean.setTipoPrEP(tipo);
			    bean.setDataInizio(dataInizio);
			    bean.setStatoPrEP(isAttiva);

			    if (isAttiva) {
			        ConfiguraPromPrEPCLIController smsController = new ConfiguraPromPrEPCLIController();
			        smsController.avvia(bean, scanner);
			    } else {
			        ConfiguraOldPrEPCLIController oldController = new ConfiguraOldPrEPCLIController();
			        oldController.avviaConfigurazione(bean, scanner);
			    }
			    completato = true;
			} catch (DatiIncompletiException e) {
			    ViewCLI.stampaErrore(e.getMessage());
			} catch (DatabaseNonRaggiungibileException e) {
			    ViewCLI.stampaErroreCriticoEChiudi(e.getMessage());
			    throw e;
			}
    }
}
	
	private TipologiaPrEP leggiTipoPrEP(Scanner scanner) {
		while (true) {
			ViewCLI.stampaMessaggio("Che tipo di PrEP vuoi configurare?\n");
			ViewCLI.mostraMenu(
				"Daily",
				"On Demand"
			);
			String risposta = scanner.nextLine().trim();
			if (risposta.equalsIgnoreCase("q")) {
				return null;
			}
			if (risposta.equals("1")) {
				return TipologiaPrEP.DAILY;
			}
			if (risposta.equals("2")) {
				return TipologiaPrEP.ON_DEMAND;
			}
			ViewCLI.stampaInvalido();
		}
	}
	
	private String leggiStatoPrEP(Scanner scanner) {
		while (true) {
			ViewCLI.stampaMessaggio("Stai assumendo questa PrEP attualmente? [si/no]: ");
			String risposta = scanner.nextLine().trim();

			if (risposta.equalsIgnoreCase("q")) {
				return "INDIETRO";
			}
			if (risposta.equalsIgnoreCase("si") || risposta.equalsIgnoreCase("sì")) {
				return "SI";
			}
			if (risposta.equalsIgnoreCase("no")) {
				return "NO";
			}
			ViewCLI.stampaInvalido();
		}
	}
	
	private static LocalDate leggiData(Scanner scanner) {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
		
		while (true) {
			System.out.print("Inserisci la data di inizio [gg/mm/aaaa]: ");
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

