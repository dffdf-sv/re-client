package dev.reclient.lite;

import dev.reclient.client.SharedClientRuntime;
import dev.reclient.core.ClientEdition;
import net.fabricmc.api.ClientModInitializer;

public final class ReClientLiteClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        SharedClientRuntime.initialize(ClientEdition.LITE);
    }
}
