package fr.glia.technoweb.tp.echange;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class StatutLotNonModifiableException extends RuntimeException {

    public StatutLotNonModifiableException(String message) {
        super(message);
    }
}
