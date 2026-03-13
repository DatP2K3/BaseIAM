package com.online.pdai.exception;

import lombok.Getter;

@Getter
public enum PDAIError implements ResponseError {
    UNAUTHENTICATED(1001, "error.unauthenticated"),
    USER_NOT_EXISTED(1002, "error.user.not.existed"),
    ROLE_NOT_EXISTED(1003, "error.role.not.existed"),
    USER_ROLE_NOT_EXISTED(1004, "error.user.role.not.existed"),
    CAN_NOT_CREATE_TOKEN(1005, "error.cannot.create.token"),
    TOKEN_INVALID(1006, "error.token.invalid"),
    TOKEN_SIGNATURE_INVALID(1007, "error.token.signature.invalid"),
    TOKEN_EXPIRED(1008, "error.token.expired"),
    ROLE_IS_ALREADY_EXIST(1009, "error.role.already.exist"),
    CANNOT_DELETE_ROLE_WHILE_SOMEONE_IS_ACTIVE(1010, "error.cannot.delete.role.active"),
    USER_IS_ALREADY_EXIST(1011, "error.user.already.exist"),
    CANT_NOT_SEND_EMAIL(1018, "error.cannot.send.email"),
    INVALID_OTP(1019, "error.invalid.otp"),
    OTP_EXPIRED(1020, "error.otp.expired"),
    UNAUTHORIZED(1023, "error.unauthorized"),
    ;
    private final Integer code;
    private final String messageKey;

    PDAIError(int code, String messageKey) {
        this.code = code;
        this.messageKey = messageKey;
    }

    @Override
    public String getName() {
        return name();
    }

    @Override
    public String getMessage() {
        return messageKey;
    }

    @Override
    public int getStatus() {
        return 400;
    }

    @Override
    public Integer getCode() {
        return code;
    }
}
