package it.tiriguarda.dao.mem;

import java.util.List;
import java.util.logging.Logger;

import it.tiriguarda.dao.UtenteDAO;
import it.tiriguarda.domain.Utente;

public class UtenteDAOMem implements UtenteDAO {
    private static final Logger logger = Logger.getLogger(UtenteDAOMem.class.getName());
    private static List<Utente> utentiInMemoria = Storage.getInstance().getUtenti();
    
    @Override
    public void registraUtente(Utente utente) {
        utentiInMemoria.add(utente);
    }
    
    @Override
    public Utente trovaPerUsername(String username) {
        for (Utente u : utentiInMemoria) {
            if (u.getUsername().equals(username)) {
                Utente utente = new Utente(u.getUsername(), u.getPassword(), u.getSessoBiologico(), u.getNumeroTelefono());
                
                return utente;
            }
        }
        return null;
    }
    
    
    @Override
    public void aggiornaPwdUtente(Utente utente) {
        for (Utente u : utentiInMemoria) {
            if (u.getUsername().equals(utente.getUsername())) {
                u.setPassword(utente.getPassword());
                return;
            }
        }
        logger.warning("Impossibile aggiornare password: utente non trovato in memoria (" + utente.getUsername() + ")");
    }
    
    @Override
    public void aggiornaTelUtente(Utente utente) {
        for (Utente u : utentiInMemoria) {
            if (u.getUsername().equals(utente.getUsername())) {
                u.setNumeroTelefono(utente.getNumeroTelefono());
                return;
            }
        }
        logger.warning("Impossibile aggiornare telefono: utente non trovato in memoria (" + utente.getUsername() + ")");
    }
    
    @Override
    public String recuperaNumeroTelefono(String username) {
        for (Utente u : utentiInMemoria) {
            if (u.getUsername().equals(username)) {
                return u.getNumeroTelefono();
            }
        }
        logger.warning(() ->"Impossibile recuperare telefono: utente non trovato in memoria ( " + username + " )");
        return null;
    }
    
}