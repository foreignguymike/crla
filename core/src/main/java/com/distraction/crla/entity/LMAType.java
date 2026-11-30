package com.distraction.crla.entity;

public enum LMAType {
    V1(1),
    V2(-1)
    ;
    public int simul;
    LMAType(int simul) {
        this.simul = simul;
    }
}
