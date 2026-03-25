package com.tino.hardcore;

public interface ServerPlayerDevice {
    void setRespawnTime(long timestamp);

    long getRespawnTime();

    void setPersonalPenalty(int ticks);

    int getPersonalPenalty();

    void setHollowed(boolean isHollowed);

    boolean isHollowed();
}
