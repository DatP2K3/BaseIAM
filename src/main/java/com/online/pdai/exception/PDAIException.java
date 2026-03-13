package com.online.pdai.exception;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PDAIException extends RuntimeException {
    private PDAIError PDAIError;

    public PDAIException(PDAIError PDAIError) {
        super(PDAIError.getMessage());
        this.PDAIError = PDAIError;
    }
}
