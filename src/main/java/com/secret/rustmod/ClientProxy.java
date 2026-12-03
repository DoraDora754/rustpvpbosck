package com.secret.rustmod;

public class ClientProxy extends CommonProxy {
    @Override public void preInit() { ClientHandler.init(); }
}
