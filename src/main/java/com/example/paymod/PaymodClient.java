package com.example.paymod;

import net.fabricmc.api.ClientModInitializer;

/** Client entrypoint: registers the //pay command tree on the client. */
public class PaymodClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        PayCommands.init();
    }
}
