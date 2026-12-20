package dev.reclient.full;

import dev.reclient.client.SharedClientRuntime;
import dev.reclient.core.ClientEdition;
import net.fabricmc.api.ClientModInitializer;

public final class ReClientFullClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        SharedClientRuntime.initialize(ClientEdition.FULL);
    }
}
