package it.tiriguarda.controller.cli;

import java.util.Scanner;

public class MenuPrEPCLIController {
	
	public void avviaPrEP(Scanner scanner) {
		boolean fine = false;
		while(!fine) {
			ViewCLI.stampaTitolo("Menu prep");
			ViewCLI.mostraMenu(
					"Configura PrEP",
					"Annulla PrEP");
			
			String scelta = scanner.nextLine();
			switch(scelta) {
				case "1":
					ConfiguraPrEPCLIController configuraController = new ConfiguraPrEPCLIController();
					configuraController.avviaConfigurazione(scanner);
					break;
				case "2":
					AnnullaPrEPCLIController annullaController = new AnnullaPrEPCLIController();
					annullaController.avvioAnnullamento(scanner);
					break;
				case "q":
					return;
				default:
					ViewCLI.stampaInvalido();
			}
		}
	}
	
}
