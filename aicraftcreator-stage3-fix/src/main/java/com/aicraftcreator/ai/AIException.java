package com.aicraftcreator.ai;

/** Carries a translation key suffix that is safe to show to the player. */
public class AIException extends RuntimeException {
    public AIException(String code) {
        super(code);
    }
}
