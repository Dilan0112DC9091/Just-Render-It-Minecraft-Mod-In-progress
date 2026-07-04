import com.dilandev.just_render_it.data.DataRecorder;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;

public void onInitializeClient() {
    ClientTickEvents.END_CLIENT_TICK.register(client -> {
        if (client.player != null) {
            // Esto se ejecuta 20 veces por segundo automáticamente
            DataRecorder.recordTick(
                client.player.getX(),
                client.player.getY(),
                client.player.getZ(),
                client.player.getYRot(),
                client.player.getXRot()
            );
        }
    });
}