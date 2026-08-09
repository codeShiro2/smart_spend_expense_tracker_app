package com.github.codeShiro2.guvismartspend.enums;

import lombok.Getter;

public enum Purpose {
    REGISTER,
    RESET_PASSWORD;

    public String getPurpose(){
        return name();
    }
}
