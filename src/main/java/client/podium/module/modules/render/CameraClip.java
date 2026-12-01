package client.podium.module.modules.render;

import client.podium.module.Category;
import client.podium.module.Module;

public class CameraClip extends Module {

    public CameraClip() {
        super("Camera Clip", "Allows the third-person camera to clip through walls", Category.RENDER);
    }
    // Applied via mixin that skips block collision in CameraEntityAccessor
}
