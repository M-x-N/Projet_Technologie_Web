package fr.glia.technoweb.tp.compte;

import lombok.Getter;

@Getter
public class CompteDejaExistantException extends RuntimeException {

    private final String champ;

    public CompteDejaExistantException(String champ, String message) {
        super(message);
        this.champ = champ;
    }
}
